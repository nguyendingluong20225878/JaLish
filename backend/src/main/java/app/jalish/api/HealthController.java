package app.jalish.api;

import app.jalish.application.ReadinessProbe;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final ReadinessProbe readiness;
    public HealthController(ReadinessProbe readiness) { this.readiness=readiness; }
    @GetMapping("/health/live") public Map<String,String> live() { return Map.of("status","live"); }
    @GetMapping("/health/ready") public ResponseEntity<Map<String,String>> ready() {
        try {
            if (readiness.isReady()) return ResponseEntity.ok(Map.of("status","ready"));
        } catch (Exception ignored) { /* never expose a connection string */ }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("status","not_ready"));
    }
}
