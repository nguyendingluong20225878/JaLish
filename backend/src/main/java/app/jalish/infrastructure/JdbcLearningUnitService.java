package app.jalish.infrastructure;

import app.jalish.application.AuthProblem;
import app.jalish.application.AuthService;
import app.jalish.application.LearningContentService;
import app.jalish.application.LearningDependencyUnavailable;
import app.jalish.application.LearningUnitService;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JdbcLearningUnitService implements LearningUnitService {
    private final AuthService auth;
    private final LearningContentService content;
    private final boolean localPublishEnabled;

    public JdbcLearningUnitService(AuthService auth,LearningContentService content,
            @Value("${jalish.learning.local-publish-enabled:false}") boolean localPublishEnabled) {
        this.auth=auth;this.content=content;this.localPublishEnabled=localPublishEnabled;
    }

    @Override @Transactional(readOnly=true)
    public Unit get(UUID learner) {
        try {
            auth.requireLearningProfile(learner,"en","ja");
            if (!localPublishEnabled) throw new AuthProblem(404,"UNIT_UNAVAILABLE");
            var published=content.published();
            List<Option> options=published.options().stream()
                    .map(option->new Option(option.id(),option.text())).toList();
            var visibleKeys=new HashSet<>(List.of("title","objective","prompt"));
            options.forEach(option->visibleKeys.add("option:"+option.id()));
            List<Attribution> attribution=published.attribution().stream()
                    .filter(item->visibleKeys.contains(item.componentKey()))
                    .map(item->new Attribution(item.componentKey(),item.attribution())).toList();
            return new Unit(published.unitId(),published.unitRevisionId(),published.titleEn(),
                    published.objectiveEn(),new Activity(published.activityId(),published.activityRevisionId(),
                    "single_choice",1,published.promptEn(),options,published.pairRevisionId(),attribution),
                    new Progress("not_started",0,false));
        } catch (DataAccessException error) {
            throw new LearningDependencyUnavailable(error);
        }
    }
}
