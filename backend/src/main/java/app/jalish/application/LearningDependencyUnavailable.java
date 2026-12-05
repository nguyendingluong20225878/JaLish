package app.jalish.application;

/** A transient Auth/Content/PostgreSQL read failure; details stay out of the API response. */
public final class LearningDependencyUnavailable extends RuntimeException {
    public LearningDependencyUnavailable(Throwable cause) { super("Learning data is temporarily unavailable",cause); }
}
