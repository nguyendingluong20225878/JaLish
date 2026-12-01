package app.jalish.infrastructure;

import app.jalish.application.DemoProblem;
import app.jalish.application.DemoService;
import app.jalish.domain.DemoSchedule;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JdbcDemoService implements DemoService {
    private final JdbcTemplate db;
    public JdbcDemoService(JdbcTemplate db) { this.db = db; }

    @Transactional
    public Session newSession() {
        UUID learner = UUID.randomUUID(), session = UUID.randomUUID();
        db.update("INSERT INTO demo_learners(id) VALUES (?)", learner);
        db.update("INSERT INTO demo_sessions(id,learner_id) VALUES (?,?)", session, learner);
        return new Session(session, learner);
    }

    public UUID learner(String rawSession) {
        if (rawSession == null) throw problem(HttpStatus.UNAUTHORIZED, "SESSION_REQUIRED", "Start a connected demo session.");
        UUID id;
        try { id = UUID.fromString(rawSession); }
        catch (IllegalArgumentException ex) { throw problem(HttpStatus.UNAUTHORIZED, "SESSION_REQUIRED", "Start a connected demo session."); }
        List<UUID> users = db.query("SELECT learner_id FROM demo_sessions WHERE id=?", (rs, n) -> rs.getObject(1, UUID.class), id);
        if (users.isEmpty()) throw problem(HttpStatus.UNAUTHORIZED, "SESSION_REQUIRED", "Start a connected demo session.");
        return users.getFirst();
    }

    @Transactional
    public Map<String,Object> saveProfile(UUID learner, Profile p) {
        if (!"en".equals(p.knownLanguage()) || !"ja".equals(p.targetLanguage())
                || !List.of("A2","B1","B2","C1","unknown").contains(p.knownLevel())
                || !"N5".equals(p.targetLevel()))
            throw problem(HttpStatus.BAD_REQUEST, "INVALID_PROFILE", "Choose two different languages and valid levels.");
        db.update("INSERT INTO demo_profiles VALUES (?,?,?,?,?) ON CONFLICT (learner_id) DO UPDATE SET known_language=excluded.known_language,target_language=excluded.target_language,known_level=excluded.known_level,target_level=excluded.target_level",
                learner, p.knownLanguage(), p.targetLanguage(), p.knownLevel(), p.targetLevel());
        return Map.of("profile", p);
    }

    public Map<String,Object> unit(UUID learner) {
        requireProfile(learner);
        Map<String,Object> unit = db.queryForMap("SELECT id,revision_id AS \"revisionId\",title_en AS title,objective_en AS objective FROM demo_units WHERE slug='self-introduction'");
        List<Map<String,Object>> pairs = db.queryForList("SELECT p.id,p.revision_id AS \"revisionId\",(en.display_text || ' (' || en.definition_en || ')') AS \"senseEn\",ja.display_text AS \"displayJa\",ja.reading_ja AS \"readingJa\",p.context_en AS \"contextEn\",p.context_ja AS \"contextJa\" FROM demo_pairs p JOIN demo_senses en ON en.id=p.en_sense_id JOIN demo_senses ja ON ja.id=p.ja_sense_id WHERE p.unit_id=? ORDER BY p.id", unit.get("id"));
        Map<String,Object> question = db.queryForMap("SELECT id,prompt_en AS prompt FROM demo_questions WHERE unit_id=?",unit.get("id"));
        question.put("options",db.queryForList("SELECT id,label FROM demo_options WHERE question_id=? ORDER BY position",question.get("id")));
        unit.put("pairs",pairs);
        unit.put("question",question);
        unit.put("grammar",Map.of("pattern","A は B です","exampleEn","I am a student.","exampleJa","私は学生です。","note","は marks the topic; です makes the statement polite."));
        unit.put("reading",Map.of("textJa","私はアンです。学生です。","textEn","I am Ann. I am a student."));
        unit.put("listening",Map.of("transcriptJa","はじめまして。私はアンです。学生です。よろしくお願いします。","transcriptEn","Nice to meet you. I am Ann. I am a student. Pleased to meet you.","audioKind","browser-speech-mock"));
        Integer attempts = db.queryForObject("SELECT count(*) FROM demo_attempts WHERE learner_id=?", Integer.class, learner);
        return Map.of("unit",unit,"progress",Map.of("attempted",attempts != null && attempts > 0,"sample",true));
    }

    @Transactional
    public Map<String,Object> submit(UUID learner, Attempt a) {
        requireProfile(learner);
        lockLearner(learner);
        String hash = hash(a.unitRevisionId()+"|"+a.questionId()+"|"+a.optionId());
        List<Map<String,Object>> prior = db.queryForList("SELECT request_hash,correct FROM demo_attempts WHERE learner_id=? AND attempt_id=?",learner,a.attemptId());
        if (!prior.isEmpty()) {
            if (!prior.getFirst().get("request_hash").equals(hash)) throw problem(HttpStatus.CONFLICT,"ATTEMPT_ID_REUSED","This attempt ID was used with different answers.");
            return attemptResult(a.questionId(), (boolean) prior.getFirst().get("correct"));
        }
        Integer validRevision = db.queryForObject("SELECT count(*) FROM demo_units WHERE revision_id=?",Integer.class,a.unitRevisionId());
        if (validRevision == null || validRevision == 0) throw problem(HttpStatus.CONFLICT,"UNIT_REVISION_CHANGED","Reload this unit before submitting.");
        List<Boolean> choices = db.query("SELECT o.is_correct FROM demo_options o JOIN demo_questions q ON q.id=o.question_id JOIN demo_units u ON u.id=q.unit_id WHERE o.id=? AND q.id=? AND u.revision_id=?",
                (rs,n)->rs.getBoolean(1),a.optionId(),a.questionId(),a.unitRevisionId());
        if (choices.isEmpty()) throw problem(HttpStatus.BAD_REQUEST,"INVALID_OPTION","Choose an option from this question.");
        boolean correct = choices.getFirst();
        db.update("INSERT INTO demo_attempts(learner_id,attempt_id,unit_revision_id,question_id,option_id,request_hash,correct) VALUES (?,?,?,?,?,?,?)",
                learner,a.attemptId(),a.unitRevisionId(),a.questionId(),a.optionId(),hash,correct);
        db.update("INSERT INTO demo_schedules(learner_id,pair_id,direction,due_at) SELECT ?,id,d,now() FROM demo_pairs CROSS JOIN (VALUES ('en_to_ja'),('ja_to_en')) AS directions(d) WHERE unit_id=(SELECT id FROM demo_units WHERE revision_id=?) ON CONFLICT DO NOTHING",
                learner,a.unitRevisionId());
        return attemptResult(a.questionId(),correct);
    }

    private Map<String,Object> attemptResult(UUID questionId, boolean correct) {
        Map<String,Object> q=db.queryForMap("SELECT o.id AS correct_id,q.explanation_en AS explanation FROM demo_questions q JOIN demo_options o ON o.question_id=q.id AND o.is_correct WHERE q.id=?",questionId);
        return Map.of("correct",correct,"correctOptionId",q.get("correct_id"),"explanation",q.get("explanation"),"reviewReady",true);
    }

    public Map<String,Object> reviews(UUID learner, String direction) {
        validDirection(direction);
        requireProfile(learner);
        List<Map<String,Object>> cards = db.query("SELECT p.id,p.revision_id,(en.display_text || ' (' || en.definition_en || ')') AS sense_en,ja.display_text AS display_ja,ja.reading_ja,p.context_en,p.context_ja,s.version FROM demo_schedules s JOIN demo_pairs p ON p.id=s.pair_id JOIN demo_senses en ON en.id=p.en_sense_id JOIN demo_senses ja ON ja.id=p.ja_sense_id WHERE s.learner_id=? AND s.direction=? AND s.due_at<=now() ORDER BY s.due_at,p.id LIMIT 20",
                (rs,n)->card(rs,direction),learner,direction);
        return Map.of("cards",cards);
    }

    private Map<String,Object> card(ResultSet rs, String direction) throws SQLException {
        boolean enFirst=direction.equals("en_to_ja");
        Map<String,Object> card=new LinkedHashMap<>();
        card.put("pairId",rs.getObject("id",UUID.class));
        card.put("pairRevisionId",rs.getObject("revision_id",UUID.class));
        card.put("front",enFirst?rs.getString("sense_en"):rs.getString("display_ja"));
        card.put("context",enFirst?rs.getString("context_en"):rs.getString("context_ja"));
        card.put("answer",enFirst?rs.getString("display_ja"):rs.getString("sense_en"));
        card.put("reading",rs.getString("reading_ja"));
        card.put("version",rs.getLong("version"));
        return card;
    }

    @Transactional
    public Map<String,Object> review(UUID learner, Review r) {
        validDirection(r.direction());
        if (r.rating()<1 || r.rating()>4 || r.baseVersion()<0) throw problem(HttpStatus.BAD_REQUEST,"INVALID_REVIEW","Choose a rating from 1 to 4.");
        lockLearner(learner);
        String hash=hash(r.pairId()+"|"+r.pairRevisionId()+"|"+r.direction()+"|"+r.baseVersion()+"|"+r.rating());
        List<Map<String,Object>> prior=db.queryForList("SELECT request_hash,result_version,result_due_at FROM demo_review_events WHERE learner_id=? AND event_id=?",learner,r.eventId());
        if (!prior.isEmpty()) {
            Map<String,Object> old=prior.getFirst();
            if (!old.get("request_hash").equals(hash)) throw problem(HttpStatus.CONFLICT,"EVENT_ID_REUSED","This event ID was used with a different review.");
            return Map.of("accepted",true,"scheduleVersion",old.get("result_version"),"dueAt",((Timestamp)old.get("result_due_at")).toInstant());
        }
        List<Map<String,Object>> schedules=db.queryForList("SELECT s.version,p.revision_id FROM demo_schedules s JOIN demo_pairs p ON p.id=s.pair_id WHERE s.learner_id=? AND s.pair_id=? AND s.direction=? FOR UPDATE OF s",learner,r.pairId(),r.direction());
        if (schedules.isEmpty()) throw problem(HttpStatus.NOT_FOUND,"CARD_NOT_FOUND","This card is not assigned to this learner.");
        Map<String,Object> current=schedules.getFirst();
        if (!current.get("revision_id").equals(r.pairRevisionId())) throw problem(HttpStatus.CONFLICT,"PAIR_REVISION_CHANGED","Reload this card before reviewing.");
        long version=((Number)current.get("version")).longValue();
        if (version!=r.baseVersion()) throw problem(HttpStatus.CONFLICT,"STALE_REVIEW","This card changed. Review it again.");
        Instant due=DemoSchedule.nextDue(Instant.now(),r.rating()).truncatedTo(ChronoUnit.MICROS);
        db.update("INSERT INTO demo_review_events(learner_id,event_id,pair_id,pair_revision_id,direction,base_version,rating,request_hash,result_version,result_due_at) VALUES (?,?,?,?,?,?,?,?,?,?)",
                learner,r.eventId(),r.pairId(),r.pairRevisionId(),r.direction(),r.baseVersion(),r.rating(),hash,version+1,Timestamp.from(due));
        db.update("UPDATE demo_schedules SET version=?,due_at=? WHERE learner_id=? AND pair_id=? AND direction=?",version+1,Timestamp.from(due),learner,r.pairId(),r.direction());
        return Map.of("accepted",true,"scheduleVersion",version+1,"dueAt",due);
    }

    private void requireProfile(UUID learner) {
        Integer count=db.queryForObject("SELECT count(*) FROM demo_profiles WHERE learner_id=?",Integer.class,learner);
        if (count==null || count==0) throw problem(HttpStatus.CONFLICT,"PROFILE_REQUIRED","Choose your learning direction first.");
    }
    private void lockLearner(UUID learner) { db.queryForObject("SELECT id FROM demo_learners WHERE id=? FOR UPDATE",UUID.class,learner); }
    private void validDirection(String direction) {
        if (!List.of("en_to_ja","ja_to_en").contains(direction)) throw problem(HttpStatus.BAD_REQUEST,"INVALID_DIRECTION","Choose a valid review direction.");
    }
    private static DemoProblem problem(HttpStatus status,String code,String message) { return new DemoProblem(status.value(),code,message); }
    private static String hash(String data) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
