package app.jalish.application;

import java.util.UUID;

/**
 * Practice attempts for one single-choice activity (ADR 0006 2A/3A).
 * The learner always comes from the Auth principal; requests never carry a user ID.
 */
public interface LearningAttemptService {
    /** Grades a new attempt or replays the committed response for the same learner, attemptId and payload. */
    Result submit(UUID learner, UUID activityId, Submit input);

    /** Committed progress of this learner for one unit; {@code not_started/0/false} when nothing was committed. */
    Progress progress(UUID learner, UUID unitId);

    record Submit(UUID attemptId, UUID unitRevisionId, UUID activityRevisionId, UUID pairRevisionId,
                  UUID selectedOptionId, Long baseVersion) {}
    record ResultProgress(String state, long version) {}
    record Result(UUID attemptId, UUID unitRevisionId, UUID activityRevisionId, boolean correct,
                  UUID correctOptionId, String explanationEn, ResultProgress progress) {}
    record Progress(String state, long version, boolean persisted) {}
}
