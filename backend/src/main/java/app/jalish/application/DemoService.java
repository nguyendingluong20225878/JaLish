package app.jalish.application;

import java.util.Map;
import java.util.UUID;

/** Contract used by the API; persistence belongs to the infrastructure adapter. */
public interface DemoService {
    record Session(UUID id, UUID learnerId) {}
    record Profile(String knownLanguage, String targetLanguage, String knownLevel, String targetLevel) {}
    record Attempt(UUID attemptId, UUID questionId, UUID optionId, UUID unitRevisionId) {}
    record Review(UUID eventId, UUID pairId, UUID pairRevisionId, String direction, long baseVersion, int rating) {}

    Session newSession();
    UUID learner(String rawSession);
    Map<String,Object> saveProfile(UUID learner, Profile profile);
    Map<String,Object> unit(UUID learner);
    Map<String,Object> submit(UUID learner, Attempt attempt);
    Map<String,Object> reviews(UUID learner, String direction);
    Map<String,Object> review(UUID learner, Review review);
}
