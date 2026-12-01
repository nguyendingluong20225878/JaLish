package app.jalish;

import app.jalish.api.HealthController;
import app.jalish.application.ReadinessProbe;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTest {
    @Test
    void livenessDoesNotDependOnDatabaseAndReadinessHidesFailure() {
        ReadinessProbe unavailable = () -> {
            throw new IllegalStateException("database connection details must stay private");
        };
        HealthController controller = new HealthController(unavailable);

        assertEquals("live", controller.live().get("status"));
        var response = controller.ready();
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("not_ready", response.getBody().get("status"));
    }
}
