package app.jalish.application;

/** Infrastructure dependency failure that the API may expose as a retryable 503. */
public final class DemoDependencyUnavailable extends RuntimeException {
    public DemoDependencyUnavailable(Throwable cause) {
        super("The connected demo is temporarily unavailable.", cause);
    }
}
