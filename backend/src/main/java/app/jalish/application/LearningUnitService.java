package app.jalish.application;

import java.util.List;
import java.util.UUID;

/**
 * Pre-submit read contract: no answer, rubric or explanation. Progress is the learner's committed
 * practice progress, or {@code not_started/0/persisted=false} before the first committed attempt.
 */
public interface LearningUnitService {
    Unit get(UUID learner);

    record Option(UUID id,String text) {}
    record Attribution(String componentKey,String text) {}
    record Activity(UUID activityId,UUID activityRevisionId,String type,int schemaVersion,String prompt,
                    List<Option> options,UUID pairRevisionId,List<Attribution> attribution) {}
    record Progress(String state,long version,boolean persisted) {}
    record Unit(UUID unitId,UUID unitRevisionId,String titleEn,String objectiveEn,
                Activity activity,Progress progress) {}
}
