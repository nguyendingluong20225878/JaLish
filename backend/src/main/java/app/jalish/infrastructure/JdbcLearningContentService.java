package app.jalish.infrastructure;

import app.jalish.application.AuthProblem;
import app.jalish.application.AuthService;
import app.jalish.application.LearningContentService;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JdbcLearningContentService implements LearningContentService {
    private static final String SLUG="self-introduction";
    private final JdbcTemplate db;
    private final AuthService auth;
    private final boolean localPublishEnabled;

    public JdbcLearningContentService(JdbcTemplate db,AuthService auth,
            @Value("${jalish.learning.local-publish-enabled:false}") boolean localPublishEnabled) {
        this.db=db;this.auth=auth;this.localPublishEnabled=localPublishEnabled;
    }
    private String required(String value) {
        if (value==null || value.isBlank() || value.length()>2000) throw new AuthProblem(400,"INVALID_LEARNING_CONTENT");
        return value.strip();
    }
    private AuthoredText checked(AuthoredText part) {
        if (part==null || !"original".equals(part.sourceKind())) throw new AuthProblem(400,"ORIGINAL_CONTENT_ONLY");
        required(part.text());required(part.authorName());required(part.referenceNote());
        required(part.rightsBasis());required(part.licenseCode());required(part.attribution());
        return part;
    }
    private void provenance(UUID revision,String key,AuthoredText part) {
        db.update("""
            INSERT INTO learning_component_provenance(id,unit_revision_id,component_key,author_name,source_kind,
                reference_note,rights_basis,license_code,attribution) VALUES (?,?,?,?,?,?,?,?,?)
            """,UUID.randomUUID(),revision,key,required(part.authorName()),part.sourceKind(),
                required(part.referenceNote()),required(part.rightsBasis()),required(part.licenseCode()),
                required(part.attribution()));
    }
    @Override @Transactional
    public Revision create(UUID actor,Create input) {
        auth.requireRole(actor,"editor");
        if (input==null || input.pairRevisionId()==null || input.options()==null
                || input.options().size()<2 || input.options().size()>4) throw new AuthProblem(400,"INVALID_LEARNING_CONTENT");
        checked(input.titleEn());checked(input.objectiveEn());checked(input.promptEn());checked(input.explanationEn());
        int correct=0;
        var seen=new HashSet<String>();
        for (OptionInput option:input.options()) {
            if (option==null) throw new AuthProblem(400,"INVALID_LEARNING_CONTENT");
            checked(option.content());
            if (!seen.add(required(option.content().text()).toLowerCase(Locale.ROOT)))
                throw new AuthProblem(400,"DUPLICATE_OPTION");
            if (option.correct()) correct++;
        }
        if (correct!=1) throw new AuthProblem(400,"INVALID_CORRECT_OPTION");
        UUID unit=UUID.randomUUID(),revision=UUID.randomUUID(),activityId=UUID.randomUUID(),activity=UUID.randomUUID();
        try { db.update("INSERT INTO learning_units(id,slug) VALUES (?,?)",unit,SLUG); }
        catch(DuplicateKeyException ex) { throw new AuthProblem(409,"UNIT_EXISTS"); }
        db.update("""
            INSERT INTO learning_unit_revisions(id,unit_id,revision_no,title_en,objective_en,created_by)
            VALUES (?,?,1,?,?,?)
            """,revision,unit,required(input.titleEn().text()),required(input.objectiveEn().text()),actor);
        db.update("INSERT INTO learning_activities(id,unit_id) VALUES (?,?)",activityId,unit);
        db.update("""
            INSERT INTO learning_activity_revisions(id,unit_revision_id,activity_id,pair_revision_id,activity_type,prompt_en,
                explanation_en,created_by) VALUES (?,?,?,?,'single_choice',?,?,?)
            """,activity,revision,activityId,input.pairRevisionId(),required(input.promptEn().text()),
                required(input.explanationEn().text()),actor);
        provenance(revision,"title",input.titleEn());
        provenance(revision,"objective",input.objectiveEn());
        provenance(revision,"prompt",input.promptEn());
        provenance(revision,"explanation",input.explanationEn());
        for (int index=0;index<input.options().size();index++) {
            OptionInput option=input.options().get(index);
            UUID optionId=UUID.randomUUID();
            db.update("""
                INSERT INTO learning_activity_options(id,activity_revision_id,display_order,option_text,is_correct)
                VALUES (?,?,?,?,?)
                """,optionId,activity,index,required(option.content().text()),option.correct());
            provenance(revision,"option:"+optionId,option.content());
        }
        return new Revision(unit,revision,activity,"draft",0);
    }
    private Revision state(UUID id) {
        var rows=db.query("""
            SELECT u.id,r.id,a.id,r.status,r.version FROM learning_unit_revisions r
            JOIN learning_units u ON u.id=r.unit_id
            JOIN learning_activity_revisions a ON a.unit_revision_id=r.id WHERE r.id=?
            """,(rs,n)->new Revision(UUID.fromString(rs.getString(1)),UUID.fromString(rs.getString(2)),
                UUID.fromString(rs.getString(3)),rs.getString(4),rs.getLong(5)),id);
        if (rows.isEmpty()) throw new AuthProblem(404,"UNIT_REVISION_NOT_FOUND");
        return rows.getFirst();
    }
    @Override @Transactional
    public Revision submit(UUID actor,UUID id,long version) {
        auth.requireRole(actor,"editor");
        Revision current=state(id);
        int changed=db.update("""
            UPDATE learning_unit_revisions SET status='in_review',version=version+1
            WHERE id=? AND created_by=? AND status='draft' AND version=?
            """,id,actor,version);
        if (changed==0) throw new AuthProblem(409,"STALE_OR_FORBIDDEN");
        int activityChanged=db.update("""
            UPDATE learning_activity_revisions SET status='in_review',version=version+1
            WHERE id=? AND status='draft' AND version=?
            """,current.activityRevisionId(),version);
        if (activityChanged!=1) throw new AuthProblem(409,"STALE_REVIEW");
        return state(id);
    }
    @Override @Transactional
    public Revision approve(UUID actor,UUID id,long version,boolean rightsConfirmed) {
        auth.requireRole(actor,"publisher");
        if (!rightsConfirmed) throw new AuthProblem(400,"RIGHTS_NOT_CONFIRMED");
        var rows=db.query("""
            SELECT r.created_by,a.id,a.pair_revision_id FROM learning_unit_revisions r
            JOIN learning_activity_revisions a ON a.unit_revision_id=r.id
            WHERE r.id=? AND r.status='in_review' AND r.version=? FOR UPDATE OF r
            """,(rs,n)->new UUID[]{UUID.fromString(rs.getString(1)),UUID.fromString(rs.getString(2)),
                UUID.fromString(rs.getString(3))},id,version);
        if (rows.isEmpty()) throw new AuthProblem(409,"STALE_REVIEW");
        UUID[] current=rows.getFirst();
        if (current[0].equals(actor)) throw new AuthProblem(403,"SELF_APPROVAL_FORBIDDEN");
        Boolean pairPublished=db.queryForObject("""
            SELECT p.status='published' AND lp.archived_at IS NULL FROM pair_revisions p
            JOIN learning_pairs lp ON lp.id=p.pair_id WHERE p.id=?
            """,
                Boolean.class,current[2]);
        if (!Boolean.TRUE.equals(pairPublished)) throw new AuthProblem(409,"PAIR_REVISION_NOT_PUBLISHED");
        int activityChanged=db.update("""
            UPDATE learning_activity_revisions SET status='approved',reviewed_by=?,version=version+1
            WHERE id=? AND status='in_review' AND version=?
            """,actor,current[1],version);
        if (activityChanged!=1) throw new AuthProblem(409,"STALE_REVIEW");
        int unitChanged=db.update("""
            UPDATE learning_unit_revisions SET status='approved',reviewed_by=?,rights_confirmed=true,version=version+1
            WHERE id=? AND status='in_review' AND version=?
            """,actor,id,version);
        if (unitChanged!=1) throw new AuthProblem(409,"STALE_REVIEW");
        return state(id);
    }
    @Override @Transactional
    public Revision publish(UUID actor,UUID id,long version) {
        auth.requireRole(actor,"publisher");
        if (!localPublishEnabled) throw new AuthProblem(403,"PUBLICATION_NOT_CONFIGURED");
        Revision current=state(id);
        int changed=db.update("""
            UPDATE learning_activity_revisions SET status='published',published_at=now(),version=version+1
            WHERE id=? AND status='approved' AND version=? AND reviewed_by=? AND created_by<>?
            """,current.activityRevisionId(),version,actor,actor);
        if (changed!=1) throw new AuthProblem(409,"STALE_PUBLICATION");
        changed=db.update("""
            UPDATE learning_unit_revisions SET status='published',published_at=now(),version=version+1
            WHERE id=? AND status='approved' AND version=? AND reviewed_by=? AND created_by<>?
            """,id,version,actor,actor);
        if (changed!=1) throw new AuthProblem(409,"STALE_PUBLICATION");
        changed=db.update("UPDATE learning_units SET current_revision_id=? WHERE id=?",id,current.unitId());
        if (changed!=1) throw new AuthProblem(409,"STALE_PUBLICATION");
        return state(id);
    }
    @Override
    public Review review(UUID actor,UUID id) {
        auth.requireActive(actor);
        var rows=db.query("""
            SELECT r.created_by,r.title_en,r.objective_en,r.rights_confirmed,a.pair_revision_id,
                a.prompt_en,a.explanation_en FROM learning_unit_revisions r
            JOIN learning_activity_revisions a ON a.unit_revision_id=r.id WHERE r.id=?
            """,(rs,n)->{
                UUID creator=UUID.fromString(rs.getString(1));
                auth.requireRole(actor,creator.equals(actor)?"editor":"publisher");
                return new Review(state(id),UUID.fromString(rs.getString(5)),rs.getString(2),rs.getString(3),
                    rs.getString(6),rs.getString(7),reviewOptions(id),provenance(id),rs.getBoolean(4));
            },id);
        if (rows.isEmpty()) throw new AuthProblem(404,"UNIT_REVISION_NOT_FOUND");
        return rows.getFirst();
    }
    private List<ReviewOption> reviewOptions(UUID id) {
        return db.query("""
            SELECT o.id,o.option_text,o.is_correct FROM learning_activity_options o
            JOIN learning_activity_revisions a ON a.id=o.activity_revision_id
            WHERE a.unit_revision_id=? ORDER BY o.display_order
            """,(rs,n)->new ReviewOption(UUID.fromString(rs.getString(1)),rs.getString(2),rs.getBoolean(3)),id);
    }
    private List<Provenance> provenance(UUID id) {
        return db.query("""
            SELECT component_key,author_name,source_kind,reference_note,rights_basis,license_code,attribution
            FROM learning_component_provenance WHERE unit_revision_id=? ORDER BY component_key
            """,(rs,n)->new Provenance(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),
                rs.getString(5),rs.getString(6),rs.getString(7)),id);
    }
    @Override
    public Published published() {
        var rows=db.query("""
            SELECT u.id,r.id,a.activity_id,a.id,a.pair_revision_id,r.title_en,r.objective_en,a.prompt_en
            FROM learning_units u JOIN learning_unit_revisions r ON r.id=u.current_revision_id
            JOIN learning_activity_revisions a ON a.unit_revision_id=r.id
            JOIN pair_revisions p ON p.id=a.pair_revision_id
            JOIN learning_pairs lp ON lp.id=p.pair_id
            WHERE u.slug=? AND u.archived_at IS NULL AND r.status='published'
              AND a.status='published' AND p.status='published' AND lp.archived_at IS NULL
            """,(rs,n)->{
                UUID revision=UUID.fromString(rs.getString(2));
                var options=db.query("""
                    SELECT o.id,o.option_text FROM learning_activity_options o
                    WHERE o.activity_revision_id=? ORDER BY o.display_order
                    """,(orow,i)->new PublicOption(UUID.fromString(orow.getString(1)),orow.getString(2)),
                    UUID.fromString(rs.getString(4)));
                var attribution=db.query("""
                    SELECT component_key,attribution FROM learning_component_provenance
                    WHERE unit_revision_id=? ORDER BY component_key
                    """,(arow,i)->new PublicAttribution(arow.getString(1),arow.getString(2)),revision);
                return new Published(UUID.fromString(rs.getString(1)),revision,UUID.fromString(rs.getString(3)),
                    UUID.fromString(rs.getString(4)),UUID.fromString(rs.getString(5)),rs.getString(6),rs.getString(7),rs.getString(8),
                    options,attribution);
            },SLUG);
        if (rows.isEmpty()) throw new AuthProblem(404,"UNIT_UNAVAILABLE");
        return rows.getFirst();
    }
}
