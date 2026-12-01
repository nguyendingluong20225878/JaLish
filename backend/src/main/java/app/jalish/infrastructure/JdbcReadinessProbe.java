package app.jalish.infrastructure;

import app.jalish.application.ReadinessProbe;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class JdbcReadinessProbe implements ReadinessProbe {
    private final JdbcTemplate db;

    public JdbcReadinessProbe(JdbcTemplate db) {
        this.db = db;
    }

    @Override
    public boolean isReady() {
        Integer count = db.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE success=true", Integer.class);
        return count != null && count > 0;
    }
}
