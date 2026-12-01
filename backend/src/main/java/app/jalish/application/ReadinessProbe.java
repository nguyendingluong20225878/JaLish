package app.jalish.application;

/** Application boundary for checking whether the service can receive traffic. */
public interface ReadinessProbe {
    boolean isReady();
}
