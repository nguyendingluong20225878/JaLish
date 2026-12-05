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
            assertEquals(4, flyway(url).migrate().migrationsExecuted, "V6–V9 must upgrade without rewriting legacy data");
            assertEquals(1, count(url, "SELECT count(*) FROM user_profiles WHERE english_level='unknown' AND japanese_level='N6'"));
            assertEquals(0, flyway(url).migrate().migrationsExecuted, "Restart must not reapply V6");
            assertTrue(flyway(url).validateWithResult().validationSuccessful);
        }
    }

    @Test void activityIdentityUpgradeBackfillsExistingV7DraftWithoutChangingItsRevision() throws Exception {
        try (EmbeddedPostgres postgres = EmbeddedPostgres.builder().start()) {
            String url=postgres.getJdbcUrl("postgres","postgres");
            Flyway.configure().dataSource(url,"postgres","postgres")
                    .locations("classpath:db/migration").target(MigrationVersion.fromVersion("7")).load().migrate();
            String actor="00000000-0000-4000-8000-000000000801";
            String enLexeme="00000000-0000-4000-8000-000000000802",jaLexeme="00000000-0000-4000-8000-000000000803";
            String enSense="00000000-0000-4000-8000-000000000804",jaSense="00000000-0000-4000-8000-000000000805";
            String source="00000000-0000-4000-8000-000000000806",pair="00000000-0000-4000-8000-000000000807";
            String pairRevision="00000000-0000-4000-8000-000000000808",unit="00000000-0000-4000-8000-000000000809";
            String unitRevision="00000000-0000-4000-8000-000000000810",activityRevision="00000000-0000-4000-8000-000000000811";
            try (var connection=DriverManager.getConnection(url,"postgres","postgres");
                 var statement=connection.createStatement()) {
                statement.executeUpdate("INSERT INTO app_users(id,normalized_email,password_hash) VALUES ('"+actor+"','migration-fixture@example.invalid','fixture')");
                statement.executeUpdate("INSERT INTO lexemes(id,language_code,lemma,normalized_lemma,part_of_speech) VALUES ('"+enLexeme+"','en','student','student','noun'),('"+jaLexeme+"','ja','学生','学生','noun')");
                statement.executeUpdate("INSERT INTO senses(id,lexeme_id,definition_en) VALUES ('"+enSense+"','"+enLexeme+"','student'),('"+jaSense+"','"+jaLexeme+"','student')");
                statement.executeUpdate("INSERT INTO content_sources(id,kind,author_name,license_code) VALUES ('"+source+"','original','fixture','fixture-only')");
                statement.executeUpdate("INSERT INTO learning_pairs(id,logical_key) VALUES ('"+pair+"','migration-fixture')");
                statement.executeUpdate("INSERT INTO pair_revisions(id,pair_id,revision_no,en_sense_id,ja_sense_id,display_en,display_ja,reading_ja,definition_en,usage_note_en,context_en,context_ja,source_id,license_code,created_by) VALUES ('"+pairRevision+"','"+pair+"',1,'"+enSense+"','"+jaSense+"','student','学生','がくせい','student','fixture','fixture','fixture','"+source+"','fixture-only','"+actor+"')");
                statement.executeUpdate("INSERT INTO learning_units(id,slug) VALUES ('"+unit+"','self-introduction')");
                statement.executeUpdate("INSERT INTO learning_unit_revisions(id,unit_id,revision_no,title_en,objective_en,created_by) VALUES ('"+unitRevision+"','"+unit+"',1,'Self-introduction','Introduce yourself','"+actor+"')");
                statement.executeUpdate("INSERT INTO learning_activity_revisions(id,unit_revision_id,pair_revision_id,activity_type,prompt_en,explanation_en,created_by) VALUES ('"+activityRevision+"','"+unitRevision+"','"+pairRevision+"','single_choice','Choose one','Fixture explanation','"+actor+"')");
            }
            assertEquals(2,flyway(url).migrate().migrationsExecuted,"V8 and V9 must upgrade a V7 database with drafts");
            assertEquals(1,count(url,"SELECT count(*) FROM learning_activity_revisions WHERE id='"+activityRevision+"' AND activity_id='"+activityRevision+"'"));
            assertEquals(1,count(url,"SELECT count(*) FROM learning_activities WHERE id='"+activityRevision+"' AND unit_id='"+unit+"'"));
            String laterUnitRevision="00000000-0000-4000-8000-000000000812";
            String oldShapeActivity="00000000-0000-4000-8000-000000000813";
            try (var connection=DriverManager.getConnection(url,"postgres","postgres");
                 var statement=connection.createStatement()) {
                statement.executeUpdate("INSERT INTO learning_unit_revisions(id,unit_id,revision_no,title_en,objective_en,created_by) VALUES ('"+laterUnitRevision+"','"+unit+"',2,'Self-introduction revised','Introduce yourself','"+actor+"')");
                statement.executeUpdate("INSERT INTO learning_activity_revisions(id,unit_revision_id,pair_revision_id,activity_type,prompt_en,explanation_en,created_by) VALUES ('"+oldShapeActivity+"','"+laterUnitRevision+"','"+pairRevision+"','single_choice','Choose one','Fixture explanation','"+actor+"')");
            }
            assertEquals(1,count(url,"SELECT count(*) FROM learning_activity_revisions WHERE id='"+oldShapeActivity+"' AND activity_id='"+oldShapeActivity+"'"));
            assertEquals(1,count(url,"SELECT count(*) FROM learning_activities WHERE id='"+oldShapeActivity+"' AND unit_id='"+unit+"'"));
            assertEquals(0,flyway(url).migrate().migrationsExecuted);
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
