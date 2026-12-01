package app.jalish.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** A deterministic local demo interval, deliberately separate from FSRS. */
public final class DemoSchedule {
    private DemoSchedule() {}

    public static Instant nextDue(Instant now, int rating) {
        if (rating < 1 || rating > 4) throw new IllegalArgumentException("rating must be 1–4");
        return now.plus(switch (rating) {
            case 1 -> 1;
            case 2 -> 10;
            case 3 -> 1440;
            default -> 4320;
        }, ChronoUnit.MINUTES);
    }
}
