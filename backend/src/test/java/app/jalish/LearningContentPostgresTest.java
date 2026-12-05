package app.jalish;

import app.jalish.application.AuthProblem;
import app.jalish.application.AuthService;
import app.jalish.application.ContentService;
import app.jalish.application.LearningContentService;
import app.jalish.application.LearningContentService.AuthoredText;
import app.jalish.application.LearningContentService.Create;
import app.jalish.application.LearningContentService.OptionInput;
import app.jalish.infrastructure.JdbcLearningContentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LearningContentPostgresTest {
    private static EmbeddedPostgres embedded;
    private static synchronized String testUrl() {
        String supplied=System.getenv("JALISH_TEST_DB_URL");
        if (supplied!=null && !supplied.isBlank()) return supplied;
        try {
            if (embedded==null) embedded=EmbeddedPostgres.builder().start();
            return embedded.getJdbcUrl("postgres","postgres");
        } catch(java.io.IOException ex) { throw new IllegalStateException("Could not start PostgreSQL",ex); }
    }
    @AfterAll static void stopEmbedded() throws Exception { if (embedded!=null) embedded.close(); }
    @DynamicPropertySource
    static void dbProps(DynamicPropertyRegistry props) {
        props.add("spring.datasource.url",LearningContentPostgresTest::testUrl);
        props.add("spring.datasource.username",()->System.getenv().getOrDefault("JALISH_TEST_DB_USER",
            System.getenv("JALISH_TEST_DB_URL")!=null?"jalish":"postgres"));
        props.add("spring.datasource.password",()->System.getenv().getOrDefault("JALISH_TEST_DB_PASSWORD",
            System.getenv("JALISH_TEST_DB_URL")!=null?"local_demo_only":"postgres"));
        props.add("jalish.auth.local-key",()->"true");
        props.add("jalish.content.local-publish-enabled",()->"true");
        props.add("jalish.learning.local-publish-enabled",()->"true");
        props.add("jalish.auth.outbox-key",()->{
            byte[] key=new byte[32];new java.security.SecureRandom().nextBytes(key);
            return java.util.Base64.getEncoder().encodeToString(key);
        });
    }
    @Autowired JdbcTemplate db;
    @Autowired ContentService pairs;
    @Autowired LearningContentService learning;
    @Autowired AuthService auth;
    @Autowired MockMvc mvc;

    private UUID actor(String... roles) {
        UUID user=UUID.randomUUID();
        db.update("INSERT INTO app_users(id,normalized_email,password_hash,email_confirmed) VALUES (?,?,?,true)",
            user,"fixture-"+user+"@example.invalid","fixture-not-a-password");
        for(String role:roles) db.update("INSERT INTO user_roles(user_id,role) VALUES (?,?)",user,role);
        return user;
    }
    private static AuthoredText original(String text) {
        return new AuthoredText(text,"JaLish fixture author","original","self-authored fixture; no external source",
            "author-owned test fixture","fixture-only","JaLish test fixture");
    }
    private static Create unit(UUID pairRevision) {
        return new Create(original("Self-introduction"),original("Introduce yourself in Japanese"),
            original("Choose the natural Japanese sentence for: I am a student."),
            original("Use は to mark the topic and です for a polite statement."),pairRevision,
            List.of(new OptionInput(original("私は学生です。"),true),
                    new OptionInput(original("私は先生です。"),false)));
    }
    private ContentService.Draft draftPair(UUID editor) {
        String suffix=UUID.randomUUID().toString();
        return pairs.create(editor,new ContentService.Create("student-"+suffix,"学生-"+suffix,"noun",
            "a person studying at a school","student in a school setting","student","学生","がくせい",
            "school context","I am a student.","私は学生です。","She is a student.","彼女は学生です。",
            "original",null,"JaLish test fixture",null,"fixture-only"));
    }

    @Test void cmsUsesRealPostgresAndNeverPromotesUnreviewedFixture() throws Exception {
        UUID editor=actor("editor","publisher"),publisher=actor("publisher"),stranger=actor("learner");
        var pair=draftPair(editor);
        var invalid=unit(pair.revisionId());
        assertEquals("FORBIDDEN",assertThrows(AuthProblem.class,()->learning.create(stranger,invalid)).code());
        var external=new AuthoredText("Self-introduction","fixture","external","unreviewed source",
            "unknown","fixture-only","fixture");
        assertEquals("ORIGINAL_CONTENT_ONLY",assertThrows(AuthProblem.class,
            ()->learning.create(editor,new Create(external,invalid.objectiveEn(),invalid.promptEn(),
                invalid.explanationEn(),invalid.pairRevisionId(),invalid.options()))).code());
        var missingRights=new AuthoredText("Self-introduction","fixture","original","self-authored", "", "fixture-only","fixture");
        assertEquals("INVALID_LEARNING_CONTENT",assertThrows(AuthProblem.class,
            ()->learning.create(editor,new Create(missingRights,invalid.objectiveEn(),invalid.promptEn(),
                invalid.explanationEn(),invalid.pairRevisionId(),invalid.options()))).code());
        var draft=learning.create(editor,invalid);
        assertEquals(6,learning.review(editor,draft.unitRevisionId()).provenance().size());
        assertEquals("FORBIDDEN",assertThrows(AuthProblem.class,
            ()->learning.review(stranger,draft.unitRevisionId())).code());
        assertEquals("UNIT_EXISTS",assertThrows(AuthProblem.class,()->learning.create(editor,invalid)).code());
        assertEquals("UNIT_UNAVAILABLE",assertThrows(AuthProblem.class,learning::published).code());
        assertNull(db.queryForObject("SELECT current_revision_id FROM learning_units WHERE id=?",UUID.class,draft.unitId()));
        assertThrows(DataIntegrityViolationException.class,()->db.update(
            "UPDATE learning_units SET current_revision_id=? WHERE id=?",draft.unitRevisionId(),draft.unitId()));
        mvc.perform(get("/api/v1/cms/units/revisions/"+draft.unitRevisionId()))
            .andExpect(status().isUnauthorized());

        var submitted=learning.submit(editor,draft.unitRevisionId(),draft.version());
        assertEquals("SELF_APPROVAL_FORBIDDEN",assertThrows(AuthProblem.class,
            ()->learning.approve(editor,draft.unitRevisionId(),submitted.version(),true)).code());
        assertEquals("RIGHTS_NOT_CONFIRMED",assertThrows(AuthProblem.class,
            ()->learning.approve(publisher,draft.unitRevisionId(),submitted.version(),false)).code());
        assertEquals("PAIR_REVISION_NOT_PUBLISHED",assertThrows(AuthProblem.class,
            ()->learning.approve(publisher,draft.unitRevisionId(),submitted.version(),true)).code());
        assertEquals("in_review",learning.review(editor,draft.unitRevisionId()).revision().status());

        var pairInReview=pairs.submit(editor,pair.revisionId(),pair.version());
        var pairApproved=pairs.approve(publisher,pair.revisionId(),pairInReview.version(),true);
        pairs.publish(publisher,pair.revisionId(),pairApproved.version());
        UUID provenanceId=db.queryForObject("""
            SELECT id FROM learning_component_provenance WHERE unit_revision_id=? AND component_key='explanation'
            """,UUID.class,draft.unitRevisionId());
        db.update("DELETE FROM learning_component_provenance WHERE id=?",provenanceId);
        assertThrows(DataIntegrityViolationException.class,
            ()->learning.approve(publisher,draft.unitRevisionId(),submitted.version(),true));
        assertEquals("in_review",learning.review(editor,draft.unitRevisionId()).revision().status());
        db.update("""
            INSERT INTO learning_component_provenance(id,unit_revision_id,component_key,author_name,source_kind,
              reference_note,rights_basis,license_code,attribution)
            VALUES (?,?, 'explanation','JaLish fixture author','original','self-authored fixture; no external source',
              'author-owned test fixture','fixture-only','JaLish test fixture')
            """,UUID.randomUUID(),draft.unitRevisionId());
        var approved=learning.approve(publisher,draft.unitRevisionId(),submitted.version(),true);
        assertEquals("approved",approved.status());
        assertEquals(2,approved.version());
        assertEquals("PUBLICATION_NOT_CONFIGURED",assertThrows(AuthProblem.class,
            ()->new JdbcLearningContentService(db,auth,false)
                .publish(publisher,draft.unitRevisionId(),approved.version())).code());
        assertEquals("UNIT_UNAVAILABLE",assertThrows(AuthProblem.class,learning::published).code());
        assertThrows(DataIntegrityViolationException.class,()->db.update(
            "UPDATE learning_activity_options SET option_text='changed' WHERE activity_revision_id=?",
            draft.activityRevisionId()));

        db.execute("CREATE FUNCTION fail_learning_pointer() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN RAISE EXCEPTION 'injected failure'; END $$");
        db.execute("CREATE TRIGGER fail_learning_pointer_update BEFORE UPDATE OF current_revision_id ON learning_units FOR EACH ROW EXECUTE FUNCTION fail_learning_pointer()");
        try { assertThrows(RuntimeException.class,
            ()->learning.publish(publisher,draft.unitRevisionId(),approved.version())); }
        finally {
            db.execute("DROP TRIGGER fail_learning_pointer_update ON learning_units");
            db.execute("DROP FUNCTION fail_learning_pointer()");
        }
        assertEquals("approved",learning.review(publisher,draft.unitRevisionId()).revision().status());
        assertNull(db.queryForObject("SELECT current_revision_id FROM learning_units WHERE id=?",UUID.class,draft.unitId()));

        CountDownLatch start=new CountDownLatch(1);
        Callable<String> attempt=()->{start.await(10,TimeUnit.SECONDS);
            try { learning.publish(publisher,draft.unitRevisionId(),approved.version());return "published"; }
            catch(AuthProblem ex) { return ex.code(); }};
        try(var pool=Executors.newFixedThreadPool(2)) {
            var one=pool.submit(attempt);var two=pool.submit(attempt);start.countDown();
            var outcomes=List.of(one.get(15,TimeUnit.SECONDS),two.get(15,TimeUnit.SECONDS));
            assertTrue(outcomes.contains("published"));
            assertTrue(outcomes.contains("STALE_PUBLICATION"));
        }
        var visible=learning.published();
        assertEquals(pair.revisionId(),visible.pairRevisionId());
        assertEquals(2,visible.options().size());
        String json=new ObjectMapper().writeValueAsString(visible);
        assertFalse(json.contains("correct"));
        assertFalse(json.contains("explanationEn"));
        assertFalse(json.contains("rightsBasis"));
        assertThrows(DataIntegrityViolationException.class,()->db.update(
            "UPDATE learning_unit_revisions SET title_en='changed' WHERE id=?",draft.unitRevisionId()));
        assertThrows(DataIntegrityViolationException.class,()->db.update(
            "UPDATE learning_component_provenance SET attribution='changed' WHERE unit_revision_id=?",
            draft.unitRevisionId()));

        var openapi=new ObjectMapper().readTree(mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertTrue(openapi.path("paths").has("/api/v1/cms/units"));
        assertTrue(openapi.path("paths").has("/api/v1/cms/units/revisions/{id}/approve"));
        assertFalse(openapi.path("paths").has("/api/v1/learning/units/self-introduction"));
        assertTrue(openapi.path("paths").path("/api/v1/cms/units").path("post")
            .path("requestBody").path("content").path("application/json").path("schema").has("$ref"));
    }
}
