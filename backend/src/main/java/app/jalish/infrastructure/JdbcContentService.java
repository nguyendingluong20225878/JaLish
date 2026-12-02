package app.jalish.infrastructure;

import app.jalish.application.AuthProblem;
import app.jalish.application.AuthService;
import app.jalish.application.ContentService;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JdbcContentService implements ContentService {
    private final JdbcTemplate db;
    private final AuthService auth;
    private final boolean localPublishEnabled;
    public JdbcContentService(JdbcTemplate db,AuthService auth,
                              @Value("${jalish.content.local-publish-enabled:false}") boolean localPublishEnabled) {
        this.db=db;this.auth=auth;this.localPublishEnabled=localPublishEnabled;
    }
    private String required(String value) {
        if (value==null || value.isBlank() || value.length()>2000) throw new AuthProblem(400,"INVALID_CONTENT");
        return value.strip();
    }
    private UUID lexeme(String language,String lemma,String part) {
        String normalized=lemma.toLowerCase(Locale.ROOT);
        UUID candidate=UUID.randomUUID();
        db.update("INSERT INTO lexemes(id,language_code,lemma,normalized_lemma,part_of_speech) VALUES (?,?,?,?,?) ON CONFLICT(language_code,normalized_lemma,part_of_speech) DO NOTHING",
                candidate,language,lemma,normalized,part);
        return db.queryForObject("SELECT id FROM lexemes WHERE language_code=? AND normalized_lemma=? AND part_of_speech=?",UUID.class,language,normalized,part);
    }
    @Transactional
    public Draft create(UUID actor,Create input) {
        auth.requireRole(actor,"editor");
        if (input==null) throw new AuthProblem(400,"INVALID_CONTENT");
        String en=required(input.englishLemma()),ja=required(input.japaneseLemma()),pos=required(input.partOfSpeech());
        String enDefinition=required(input.englishDefinition()),jaDefinition=required(input.japaneseSenseDefinition());
        String displayEn=required(input.displayEnglish()),displayJa=required(input.displayJapanese());
        String reading=required(input.japaneseReading()),usage=required(input.usageNoteEnglish());
        String contextEn=required(input.contextEnglish()),contextJa=required(input.contextJapanese());
        String exampleEn=required(input.exampleEnglish()),exampleJa=required(input.exampleJapanese());
        String kind=required(input.sourceKind()),author=required(input.sourceAuthor()),license=required(input.licenseCode());
        if (!kind.equals("original") && !kind.equals("external")) throw new AuthProblem(400,"INVALID_SOURCE");
        if ((kind.equals("external") && input.sourceUrl()==null) ||
                (input.sourceUrl()!=null && !input.sourceUrl().startsWith("https://"))) throw new AuthProblem(400,"INVALID_SOURCE");
        UUID enLex=lexeme("en",en,pos),jaLex=lexeme("ja",ja,pos);
        UUID enSense=UUID.randomUUID(),jaSense=UUID.randomUUID();
        db.update("INSERT INTO senses(id,lexeme_id,definition_en) VALUES (?,?,?)",enSense,enLex,enDefinition);
        db.update("INSERT INTO senses(id,lexeme_id,definition_en) VALUES (?,?,?)",jaSense,jaLex,jaDefinition);
        UUID source=UUID.randomUUID(),pair=UUID.randomUUID(),revision=UUID.randomUUID();
        db.update("INSERT INTO content_sources(id,kind,source_url,author_name,source_version,license_code) VALUES (?,?,?,?,?,?)",
                source,kind,input.sourceUrl(),author,input.sourceVersion(),license);
        db.update("INSERT INTO learning_pairs(id,logical_key) VALUES (?,?)",pair,"pair-"+pair);
        db.update("""
            INSERT INTO pair_revisions(id,pair_id,revision_no,en_sense_id,ja_sense_id,display_en,display_ja,
              reading_ja,definition_en,usage_note_en,context_en,context_ja,source_id,source_url,license_code,created_by)
            VALUES (?,?,1,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """,revision,pair,enSense,jaSense,displayEn,displayJa,reading,enDefinition,usage,contextEn,contextJa,
                source,input.sourceUrl(),license,actor);
        db.update("INSERT INTO example_pairs(id,pair_revision_id,english_sentence,japanese_sentence) VALUES (?,?,?,?)",
                UUID.randomUUID(),revision,exampleEn,exampleJa);
        return new Draft(pair,revision,"draft",0);
    }
    private Draft state(UUID revision) {
        var rows=db.query("SELECT pair_id,id,status,version FROM pair_revisions WHERE id=?",
                (rs,n)->new Draft(UUID.fromString(rs.getString(1)),UUID.fromString(rs.getString(2)),rs.getString(3),rs.getLong(4)),revision);
        if (rows.isEmpty()) throw new AuthProblem(404,"NOT_FOUND");return rows.getFirst();
    }
    @Transactional
    public Draft submit(UUID actor,UUID revision,long version) {
        auth.requireRole(actor,"editor");
        int changed=db.update("UPDATE pair_revisions SET status='in_review',version=version+1 WHERE id=? AND created_by=? AND status='draft' AND version=?",
                revision,actor,version);
        if (changed==0) throw new AuthProblem(409,"STALE_OR_FORBIDDEN");
        return state(revision);
    }
    @Transactional
    public Draft approve(UUID actor,UUID revision,long version,boolean rightsConfirmed) {
        auth.requireRole(actor,"publisher");
        if (!rightsConfirmed) throw new AuthProblem(400,"RIGHTS_NOT_CONFIRMED");
        var source=db.query("SELECT source_id,created_by FROM pair_revisions WHERE id=? AND status='in_review' AND version=? FOR UPDATE",
                (rs,n)->new UUID[]{UUID.fromString(rs.getString(1)),UUID.fromString(rs.getString(2))},revision,version);
        if (source.isEmpty()) throw new AuthProblem(409,"STALE_REVIEW");
        if (source.getFirst()[1].equals(actor)) throw new AuthProblem(403,"SELF_APPROVAL_FORBIDDEN");
        db.update("UPDATE content_sources SET rights_confirmed_by=? WHERE id=?",actor,source.getFirst()[0]);
        db.update("UPDATE pair_revisions SET status='approved',reviewed_by=?,version=version+1 WHERE id=? AND version=?",actor,revision,version);
        return state(revision);
    }
    @Transactional
    public Draft publish(UUID actor,UUID revision,long version) {
        auth.requireRole(actor,"publisher");
        if (!localPublishEnabled) throw new AuthProblem(403,"PUBLICATION_NOT_CONFIGURED");
        var current=state(revision);
        int changed=db.update("UPDATE pair_revisions SET status='published',published_at=now(),version=version+1 WHERE id=? AND status='approved' AND version=? AND created_by<>?",
                revision,version,actor);
        if (changed==0) throw new AuthProblem(409,"STALE_PUBLICATION");
        db.update("UPDATE learning_pairs SET current_revision_id=? WHERE id=?",revision,current.pairId());
        return state(revision);
    }
    public Review review(UUID actor,UUID revision) {
        auth.requireActive(actor);
        var rows=db.query("""
            SELECT r.pair_id,r.id,r.status,r.version,r.created_by,r.display_en,r.display_ja,r.reading_ja,
              r.definition_en,r.usage_note_en,r.context_en,r.context_ja,
              s.kind,s.source_url,s.author_name,s.source_version,s.license_code,s.rights_confirmed_by IS NOT NULL
            FROM pair_revisions r JOIN content_sources s ON s.id=r.source_id WHERE r.id=?
            """,(rs,n)->{
                UUID creator=UUID.fromString(rs.getString(5));
                if (!creator.equals(actor)) auth.requireRole(actor,"publisher");
                else auth.requireRole(actor,"editor");
                UUID pair=UUID.fromString(rs.getString(1));
                List<Example> examples=examples(revision);
                return new Review(new Draft(pair,revision,rs.getString(3),rs.getLong(4)),
                        new Pair(pair,revision,rs.getString(6),rs.getString(7),rs.getString(8),rs.getString(9),
                                rs.getString(10),rs.getString(11),rs.getString(12),examples),
                        rs.getString(13),rs.getString(14),rs.getString(15),rs.getString(16),rs.getString(17),rs.getBoolean(18));
            },revision);
        if (rows.isEmpty()) throw new AuthProblem(404,"NOT_FOUND");return rows.getFirst();
    }
    public Pair detail(UUID pair) {
        var rows=db.query("""
            SELECT p.id,r.id,r.display_en,r.display_ja,r.reading_ja,r.definition_en,r.usage_note_en,r.context_en,r.context_ja
            FROM learning_pairs p JOIN pair_revisions r ON r.id=p.current_revision_id
            WHERE p.id=? AND p.archived_at IS NULL AND r.status='published'
            """,(rs,n)->pairRow(rs),pair);
        if (rows.isEmpty()) throw new AuthProblem(404,"NOT_FOUND");return rows.getFirst();
    }
    public List<Pair> search(String query,UUID cursor,int limit) {
        if (query==null || query.isBlank() || query.length()>100 || limit<1 || limit>50) throw new AuthProblem(400,"INVALID_SEARCH");
        String term="%"+query.strip()+"%";
        return db.query("""
            SELECT p.id,r.id,r.display_en,r.display_ja,r.reading_ja,r.definition_en,r.usage_note_en,r.context_en,r.context_ja
            FROM learning_pairs p JOIN pair_revisions r ON r.id=p.current_revision_id
            WHERE p.archived_at IS NULL AND r.status='published' AND (?::uuid IS NULL OR p.id>?::uuid)
              AND (r.display_en ILIKE ? OR r.display_ja ILIKE ? OR r.definition_en ILIKE ?)
            ORDER BY p.id LIMIT ?
            """,(rs,n)->pairRow(rs),cursor,cursor,term,term,term,limit);
    }
    private Pair pairRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        UUID pair=UUID.fromString(rs.getString(1)),revision=UUID.fromString(rs.getString(2));
        List<Example> examples=examples(revision);
        return new Pair(pair,revision,rs.getString(3),rs.getString(4),rs.getString(5),rs.getString(6),rs.getString(7),rs.getString(8),rs.getString(9),examples);
    }
    private List<Example> examples(UUID revision) {
        return db.query("SELECT english_sentence,japanese_sentence,japanese_reading FROM example_pairs WHERE pair_revision_id=? ORDER BY id",
                (row,n)->new Example(row.getString(1),row.getString(2),row.getString(3)),revision);
    }
}
