package app.jalish.infrastructure;

import app.jalish.application.AuthProblem;
import app.jalish.application.AuthService;
import app.jalish.application.LearningAttemptService;
import app.jalish.application.LearningDependencyUnavailable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Order of checks follows ADR 0006: input and Auth/profile, then the learner's own committed attempt
 * (replay or 409) before any retirement or version check, then new-attempt rules under row locks.
 * Nothing here logs the selected option, email or token.
 */
@Service
public class JdbcLearningAttemptService implements LearningAttemptService {
    private static final String SLUG="self-introduction";
    private final JdbcTemplate db;
    private final AuthService auth;
    private final TransactionTemplate transaction;
    private final boolean localPublishEnabled;

    public JdbcLearningAttemptService(JdbcTemplate db,AuthService auth,PlatformTransactionManager transactions,
            @Value("${jalish.learning.local-publish-enabled:false}") boolean localPublishEnabled) {
        this.db=db;this.auth=auth;this.transaction=new TransactionTemplate(transactions);
        this.localPublishEnabled=localPublishEnabled;
    }

    private record Snapshot(UUID unitId,String unitStatus,String activityStatus,boolean current,
                            boolean unitLive,boolean pairLive,String explanationEn) {}
    private record Stored(String hash,Result result) {}
    private record OptionRow(UUID id,boolean correct) {}

    @Override
    public Result submit(UUID learner,UUID activityId,Submit input) {
        validate(activityId,input);
        // The template returns only after COMMIT; a failed commit surfaces here as an unknown outcome (503).
        try {
            return transaction.execute(status->submitInTransaction(learner,activityId,input));
        } catch (DataAccessException | TransactionException error) {
            throw new LearningDependencyUnavailable(error);
        }
    }

    private Result submitInTransaction(UUID learner,UUID activityId,Submit input) {
        auth.requireLearningProfile(learner,"en","ja");
        String hash=hash(learner,activityId,input);
        Optional<Result> replay=replay(learner,input.attemptId(),hash);
        if (replay.isPresent()) return replay.get();
        if (!localPublishEnabled) throw new AuthProblem(404,"UNIT_UNAVAILABLE");

        Snapshot snapshot=snapshot(activityId,input);
        if (!"published".equals(snapshot.unitStatus()) || !"published".equals(snapshot.activityStatus()))
            throw new AuthProblem(404,"ACTIVITY_UNAVAILABLE");
        if (!snapshot.current() || !snapshot.unitLive() || !snapshot.pairLive())
            throw new AuthProblem(410,"CONTENT_RETIRED");
        List<OptionRow> options=db.query(
            "SELECT id,is_correct FROM learning_activity_options WHERE activity_revision_id=? ORDER BY display_order",
            (rs,n)->new OptionRow(UUID.fromString(rs.getString(1)),rs.getBoolean(2)),input.activityRevisionId());
        if (options.stream().noneMatch(option->option.id().equals(input.selectedOptionId())))
            throw new AuthProblem(400,"INVALID_OPTION");
        UUID correctOption=options.stream().filter(OptionRow::correct).map(OptionRow::id).findFirst()
            .orElseThrow(()->new IllegalStateException("Published activity has no correct option"));

        // Lock this learner's progress row. The version-0 placeholder exists only inside this
        // transaction and rolls back with it on any 4xx/5xx below.
        db.update("""
            INSERT INTO learning_progress(user_id,unit_id,state,version) VALUES (?,?,'not_started',0)
            ON CONFLICT (user_id,unit_id) DO NOTHING
            """,learner,snapshot.unitId());
        long version=db.queryForObject(
            "SELECT version FROM learning_progress WHERE user_id=? AND unit_id=? FOR UPDATE",
            Long.class,learner,snapshot.unitId());
        // A concurrent retry of the same attemptId may have committed while we waited for the lock.
        replay=replay(learner,input.attemptId(),hash);
        if (replay.isPresent()) return replay.get();
        if (version!=input.baseVersion()) throw new AuthProblem(409,"STALE_PROGRESS");

        boolean correct=correctOption.equals(input.selectedOptionId());
        long next=version+1;
        UUID row=UUID.randomUUID();
        db.update("""
            INSERT INTO learning_attempts(id,user_id,attempt_id,request_hash,unit_id,activity_id,unit_revision_id,
                activity_revision_id,pair_revision_id,base_version,result_version,progress_state)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,'in_progress')
            """,row,learner,input.attemptId(),hash,snapshot.unitId(),activityId,input.unitRevisionId(),
            input.activityRevisionId(),input.pairRevisionId(),version,next);
        db.update("""
            INSERT INTO learning_attempt_answers(attempt_row_id,activity_revision_id,selected_option_id,
                correct_option_id,is_correct,explanation_en) VALUES (?,?,?,?,?,?)
            """,row,input.activityRevisionId(),input.selectedOptionId(),correctOption,correct,
            snapshot.explanationEn());
        int changed=db.update("""
            UPDATE learning_progress SET state='in_progress',version=version+1,last_attempt_id=?,updated_at=now()
            WHERE user_id=? AND unit_id=? AND version=?
            """,input.attemptId(),learner,snapshot.unitId(),version);
        if (changed!=1) throw new IllegalStateException("Locked progress row changed unexpectedly");
        return new Result(input.attemptId(),input.unitRevisionId(),input.activityRevisionId(),correct,
            correctOption,snapshot.explanationEn(),new ResultProgress("in_progress",next));
    }

    @Override @Transactional(readOnly=true)
    public Progress progress(UUID learner,UUID unitId) {
        try {
            var rows=db.query("""
                SELECT state,version FROM learning_progress WHERE user_id=? AND unit_id=? AND version>0
                """,(rs,n)->new Progress(rs.getString(1),rs.getLong(2),true),learner,unitId);
            return rows.isEmpty()?new Progress("not_started",0,false):rows.getFirst();
        } catch (DataAccessException error) {
            throw new LearningDependencyUnavailable(error);
        }
    }

    private static void validate(UUID activityId,Submit input) {
        if (activityId==null || input==null || input.attemptId()==null || input.unitRevisionId()==null
                || input.activityRevisionId()==null || input.pairRevisionId()==null
                || input.selectedOptionId()==null || input.baseVersion()==null || input.baseVersion()<0
                || input.attemptId().version()!=4 || input.attemptId().variant()!=2)
            throw new AuthProblem(400,"INVALID_ATTEMPT");
    }

    /** Canonical payload binding for the idempotency key; includes the learner and every graded field. */
    static String hash(UUID learner,UUID activityId,Submit input) {
        String canonical=String.join("|","attempt-v1",learner.toString(),activityId.toString(),
            input.unitRevisionId().toString(),input.activityRevisionId().toString(),input.pairRevisionId().toString(),
            input.selectedOptionId().toString(),Long.toString(input.baseVersion()));
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private Optional<Result> replay(UUID learner,UUID attemptId,String hash) {
        List<Stored> rows=db.query("""
            SELECT t.request_hash,t.attempt_id,t.unit_revision_id,t.activity_revision_id,a.is_correct,
                   a.correct_option_id,a.explanation_en,t.progress_state,t.result_version
            FROM learning_attempts t JOIN learning_attempt_answers a ON a.attempt_row_id=t.id
            WHERE t.user_id=? AND t.attempt_id=?
            """,(rs,n)->new Stored(rs.getString(1),new Result(UUID.fromString(rs.getString(2)),
                UUID.fromString(rs.getString(3)),UUID.fromString(rs.getString(4)),rs.getBoolean(5),
                UUID.fromString(rs.getString(6)),rs.getString(7),new ResultProgress(rs.getString(8),rs.getLong(9)))),
            learner,attemptId);
        if (rows.isEmpty()) return Optional.empty();
        if (!MessageDigest.isEqual(rows.getFirst().hash().getBytes(StandardCharsets.US_ASCII),
                hash.getBytes(StandardCharsets.US_ASCII)))
            throw new AuthProblem(409,"IDEMPOTENCY_KEY_REUSED");
        return Optional.of(rows.getFirst().result());
    }

    private Snapshot snapshot(UUID activityId,Submit input) {
        // FOR SHARE makes archiving or switching the current revision wait until this attempt commits.
        var rows=db.query("""
            SELECT u.id,ur.status,a.status,u.current_revision_id IS NOT DISTINCT FROM ur.id,u.archived_at IS NULL,
                   p.status='published' AND lp.archived_at IS NULL,a.explanation_en
            FROM learning_activity_revisions a
            JOIN learning_unit_revisions ur ON ur.id=a.unit_revision_id
            JOIN learning_units u ON u.id=ur.unit_id
            JOIN pair_revisions p ON p.id=a.pair_revision_id
            JOIN learning_pairs lp ON lp.id=p.pair_id
            WHERE a.id=? AND a.activity_id=? AND a.unit_revision_id=? AND a.pair_revision_id=? AND u.slug=?
            FOR SHARE OF u,p,lp
            """,(rs,n)->new Snapshot(UUID.fromString(rs.getString(1)),rs.getString(2),rs.getString(3),
                rs.getBoolean(4),rs.getBoolean(5),rs.getBoolean(6),rs.getString(7)),
            input.activityRevisionId(),activityId,input.unitRevisionId(),input.pairRevisionId(),SLUG);
        if (rows.isEmpty()) throw new AuthProblem(404,"ACTIVITY_UNAVAILABLE");
        return rows.getFirst();
    }
}
