package app.jalish;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoundationMigrationTest {
    @Test void freshPostgresMigrationIsRepeatableWithoutResettingData() throws Exception {
        try (EmbeddedPostgres postgres = EmbeddedPostgres.builder().start()) {
            String url = postgres.getJdbcUrl("postgres", "postgres");
            Flyway initial = flyway(url);
            assertTrue(initial.migrate().migrationsExecuted > 0, "Fresh database must apply migrations");
            int historyBefore = count(url, "SELECT count(*) FROM flyway_schema_history WHERE success");
            int unitsBefore = count(url, "SELECT count(*) FROM demo_units");
            assertTrue(historyBefore > 0, "Migration history must contain successful versions");
            assertTrue(unitsBefore > 0, "The demo fixture must survive a second startup");

            Flyway restarted = flyway(url);
            assertEquals(0, restarted.migrate().migrationsExecuted,
                    "Second Flyway instance must not reapply existing migrations");
            assertTrue(restarted.validateWithResult().validationSuccessful,
                    "Migration checksums and state must remain valid after restart");
            assertEquals(historyBefore, count(url, "SELECT count(*) FROM flyway_schema_history WHERE success"),
                    "Restart must not change successful migration history");
            assertEquals(unitsBefore, count(url, "SELECT count(*) FROM demo_units"),
                    "Restart must not reset demo data");
        }
    }

    @Test void profileGuardMigrationPreservesLegacyInvalidValueAndBlocksNewOnes() throws Exception {
        try (EmbeddedPostgres postgres = EmbeddedPostgres.builder().start()) {
            String url = postgres.getJdbcUrl("postgres", "postgres");
            Flyway.configure().dataSource(url, "postgres", "postgres")
                    .locations("classpath:db/migration").target(MigrationVersion.fromVersion("5")).load().migrate();
            String legacyId = "00000000-0000-4000-8000-000000000901";
            try (var connection = DriverManager.getConnection(url, "postgres", "postgres");
                 var statement = connection.createStatement()) {
                statement.executeUpdate("INSERT INTO app_users(id,normalized_email,password_hash) VALUES ('"+legacyId+"','legacy@example.invalid','fixture')");
                statement.executeUpdate("INSERT INTO user_profiles(user_id,english_level,japanese_level) VALUES ('"+legacyId+"','unknown','N6')");
            }
            assertEquals(2, flyway(url).migrate().migrationsExecuted, "V6 and V7 must upgrade without rewriting legacy data");
            assertEquals(1, count(url, "SELECT count(*) FROM user_profiles WHERE english_level='unknown' AND japanese_level='N6'"));
            assertEquals(0, flyway(url).migrate().migrationsExecuted, "Restart must not reapply V6");
            assertTrue(flyway(url).validateWithResult().validationSuccessful);
        }
    }

    private static Flyway flyway(String url) {
        return Flyway.configure().dataSource(url, "postgres", "postgres")
                .locations("classpath:db/migration").load();
    }

    private static int count(String url, String query) throws Exception {
        try (var connection = DriverManager.getConnection(url, "postgres", "postgres");
             var statement = connection.createStatement();
             var result = statement.executeQuery(query)) {
            result.next();
            return result.getInt(1);
        }
    }
}
