package app.jalish.infrastructure;

import app.jalish.application.DemoDependencyUnavailable;
import app.jalish.application.DemoService;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.CannotCreateTransactionException;

/** Converts temporary persistence failures at the service boundary, including transaction startup. */
@Service
@Primary
public class DependencyAwareDemoService implements DemoService {
    private final DemoService delegate;

    public DependencyAwareDemoService(@Qualifier("jdbcDemoService") DemoService delegate) {
        this.delegate = delegate;
    }

    @Override public Session newSession() { return call(delegate::newSession); }
    @Override public UUID learner(String rawSession) { return call(() -> delegate.learner(rawSession)); }
    @Override public Map<String, Object> saveProfile(UUID learner, Profile profile) {
        return call(() -> delegate.saveProfile(learner, profile));
    }
    @Override public Map<String, Object> unit(UUID learner) { return call(() -> delegate.unit(learner)); }
    @Override public Map<String, Object> submit(UUID learner, Attempt attempt) {
        return call(() -> delegate.submit(learner, attempt));
    }
    @Override public Map<String, Object> reviews(UUID learner, String direction) {
        return call(() -> delegate.reviews(learner, direction));
    }
    @Override public Map<String, Object> review(UUID learner, Review review) {
        return call(() -> delegate.review(learner, review));
    }

    private static <T> T call(Supplier<T> operation) {
        try {
            return operation.get();
        } catch (DataAccessResourceFailureException | CannotCreateTransactionException ex) {
            throw new DemoDependencyUnavailable(ex);
        }
    }
}
