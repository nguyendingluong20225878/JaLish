package app.jalish.application;

import java.util.List;
import java.util.UUID;

/** A single JA-through-EN unit and one single-choice activity; learner attempts are a later slice. */
public interface LearningContentService {
    Revision create(UUID actor, Create input);
    Revision submit(UUID actor, UUID unitRevisionId, long version);
    Revision approve(UUID actor, UUID unitRevisionId, long version, boolean rightsConfirmed);
    Revision publish(UUID actor, UUID unitRevisionId, long version);
    Review review(UUID actor, UUID unitRevisionId);
    Published published();

    record AuthoredText(String text, String authorName, String sourceKind, String referenceNote,
                        String rightsBasis, String licenseCode, String attribution) {}
    record OptionInput(AuthoredText content, boolean correct) {}
    record Create(AuthoredText titleEn, AuthoredText objectiveEn, AuthoredText promptEn,
                  AuthoredText explanationEn, UUID pairRevisionId, List<OptionInput> options) {}
    record Revision(UUID unitId, UUID unitRevisionId, UUID activityRevisionId, String status, long version) {}
    record Provenance(String componentKey, String authorName, String sourceKind, String referenceNote,
                      String rightsBasis, String licenseCode, String attribution) {}
    record ReviewOption(UUID id, String text, boolean correct) {}
    record Review(Revision revision, UUID pairRevisionId, String titleEn, String objectiveEn,
                  String promptEn, String explanationEn, List<ReviewOption> options,
                  List<Provenance> provenance, boolean rightsConfirmed) {}
    record PublicOption(UUID id, String text) {}
    record PublicAttribution(String componentKey, String attribution) {}
    record Published(UUID unitId, UUID unitRevisionId, UUID activityId, UUID activityRevisionId, UUID pairRevisionId,
                     String titleEn, String objectiveEn, String promptEn,
                     List<PublicOption> options, List<PublicAttribution> attribution) {}
}
