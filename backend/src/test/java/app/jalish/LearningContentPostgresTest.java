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
import com.fasterxml.jackson.databind.JsonNode;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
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
import org.springframework.security.crypto.password.PasswordEncoder;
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
    @Autowired app.jalish.application.LearningAttemptService attempts;
    @Autowired AuthService auth;
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder passwords;

    private UUID actor(String... roles) {
        UUID user=UUID.randomUUID();
        db.update("INSERT INTO app_users(id,normalized_email,password_hash,email_confirmed) VALUES (?,?,?,true)",
            user,"fixture-"+user+"@example.invalid",passwords.encode("fixture-password-only"));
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

    private String token(UUID user) {
        return auth.login("fixture-"+user+"@example.invalid","fixture-password-only",
                "fixture-"+user).accessToken();
    }
    private JsonNode learnerGet(String bearer,int expectedStatus) throws Exception {
        var request=get("/api/v1/learning/units/self-introduction");
        if (bearer!=null) request.header("Authorization","Bearer "+bearer);
        var result=mvc.perform(request).andExpect(status().is(expectedStatus)).andReturn().getResponse();
        if (bearer!=null) assertEquals("no-store",result.getHeader("Cache-Control"));
        return result.getContentAsString().isBlank()?new ObjectMapper().createObjectNode():
                new ObjectMapper().readTree(result.getContentAsString());
    }
    private static void assertSafeSchema(JsonNode schema,JsonNode components,Set<String> visited) {
        if (schema.has("$ref")) {
            String ref=schema.path("$ref").asText();
            if (visited.add(ref)) assertSafeSchema(components.path(ref.substring(ref.lastIndexOf('/')+1)),components,visited);
            return;
        }
        schema.path("properties").fields().forEachRemaining(property -> {
            assertFalse(Set.of("isCorrect","correctOptionId","rubric","explanationEn","rightsBasis",
                    "referenceNote","sourceKind","authorName","licenseCode").contains(property.getKey()),
                    "Pre-submit schema leaked: "+property.getKey());
            assertSafeSchema(property.getValue(),components,visited);
        });
        if (schema.has("items")) assertSafeSchema(schema.path("items"),components,visited);
        schema.path("allOf").forEach(child->assertSafeSchema(child,components,visited));
        schema.path("oneOf").forEach(child->assertSafeSchema(child,components,visited));
    }

    @Test void cmsUsesRealPostgresAndNeverPromotesUnreviewedFixture() throws Exception {
        UUID editor=actor("editor","publisher"),publisher=actor("publisher"),stranger=actor("learner");
        String learnerToken=token(stranger);
        assertEquals("UNAUTHORIZED",learnerGet(null,401).path("code").asText());
        assertEquals("UNAUTHORIZED",learnerGet("not-a-jwt",401).path("code").asText());
        assertEquals("PROFILE_INCOMPLETE",learnerGet(learnerToken,403).path("code").asText());
        db.update("INSERT INTO user_profiles(user_id) VALUES (?)",stranger);
        auth.updateMe(stranger,new AuthService.ProfileUpdate("ja","en",null,null,"Asia/Tokyo",15,0));
        assertEquals("DIRECTION_UNAVAILABLE",learnerGet(learnerToken,403).path("code").asText());
        auth.updateMe(stranger,new AuthService.ProfileUpdate("en","ja",null,null,"Asia/Tokyo",15,1));
        assertEquals("UNIT_UNAVAILABLE",learnerGet(learnerToken,404).path("code").asText());
        assertEquals("FORBIDDEN",learnerGet(token(editor),403).path("code").asText());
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
        assertEquals("UNIT_UNAVAILABLE",learnerGet(learnerToken,404).path("code").asText());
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
        assertNotEquals(visible.activityId(),visible.activityRevisionId());
        assertEquals(visible.activityId(),db.queryForObject(
                "SELECT activity_id FROM learning_activity_revisions WHERE id=?",UUID.class,visible.activityRevisionId()));
        assertEquals(pair.revisionId(),visible.pairRevisionId());
        assertEquals(2,visible.options().size());
        String json=new ObjectMapper().writeValueAsString(visible);
        assertFalse(json.contains("correct"));
        assertFalse(json.contains("explanationEn"));
        assertFalse(json.contains("rightsBasis"));
        assertEquals("UNIT_UNAVAILABLE",assertThrows(AuthProblem.class,
                ()->new app.jalish.infrastructure.JdbcLearningUnitService(auth,learning,attempts,false)
                    .get(stranger)).code());
        long profileVersion=auth.me(stranger).version();
        int refreshCount=db.queryForObject("SELECT count(*) FROM refresh_sessions",Integer.class);
        JsonNode learner=learnerGet(learnerToken,200);
        assertEquals(visible.unitId().toString(),learner.path("unitId").asText());
        assertEquals(visible.unitRevisionId().toString(),learner.path("unitRevisionId").asText());
        assertEquals(visible.activityId().toString(),learner.path("activity").path("activityId").asText());
        assertEquals(visible.activityRevisionId().toString(),learner.path("activity").path("activityRevisionId").asText());
        assertEquals(pair.revisionId().toString(),learner.path("activity").path("pairRevisionId").asText());
        assertEquals(2,learner.path("activity").path("options").size());
        assertEquals("not_started",learner.path("progress").path("state").asText());
        assertEquals(0,learner.path("progress").path("version").asInt());
        assertFalse(learner.path("progress").path("persisted").asBoolean());
        assertFalse(learner.toString().matches("(?s).*(isCorrect|correctOptionId|explanationEn|rightsBasis|referenceNote|authorName|licenseCode|rubric).*"));
        assertEquals(5,learner.path("activity").path("attribution").size());
        assertEquals(profileVersion,auth.me(stranger).version());
        assertEquals(refreshCount,db.queryForObject("SELECT count(*) FROM refresh_sessions",Integer.class));
        assertEquals(0,db.queryForObject("SELECT count(*) FROM demo_attempts",Integer.class));
        assertEquals(0,db.queryForObject("SELECT count(*) FROM demo_review_events",Integer.class));
        db.update("UPDATE learning_units SET archived_at=now() WHERE id=?",visible.unitId());
        assertEquals("UNIT_UNAVAILABLE",learnerGet(learnerToken,404).path("code").asText());
        db.update("UPDATE learning_units SET archived_at=NULL WHERE id=?",visible.unitId());
        db.update("UPDATE learning_pairs SET archived_at=now() WHERE id=?",pair.pairId());
        assertEquals("UNIT_UNAVAILABLE",learnerGet(learnerToken,404).path("code").asText());
        db.update("UPDATE learning_pairs SET archived_at=NULL WHERE id=?",pair.pairId());
        db.update("UPDATE app_users SET email_confirmed=false WHERE id=?",stranger);
        assertEquals("UNAUTHORIZED",learnerGet(learnerToken,401).path("code").asText());
        db.update("UPDATE app_users SET email_confirmed=true WHERE id=?",stranger);
        db.execute("ALTER TABLE learning_units RENAME TO learning_units_temporarily_unavailable");
        try { assertEquals("DEPENDENCY_UNAVAILABLE",learnerGet(learnerToken,503).path("code").asText()); }
        finally { db.execute("ALTER TABLE learning_units_temporarily_unavailable RENAME TO learning_units"); }
        assertThrows(DataIntegrityViolationException.class,()->db.update(
            "UPDATE learning_unit_revisions SET title_en='changed' WHERE id=?",draft.unitRevisionId()));
        assertThrows(DataIntegrityViolationException.class,()->db.update(
            "UPDATE learning_component_provenance SET attribution='changed' WHERE unit_revision_id=?",
            draft.unitRevisionId()));

        var openapi=new ObjectMapper().readTree(mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertTrue(openapi.path("paths").has("/api/v1/cms/units"));
        assertTrue(openapi.path("paths").has("/api/v1/cms/units/revisions/{id}/approve"));
        JsonNode getSchema=openapi.path("paths").path("/api/v1/learning/units/self-introduction")
                .path("get").path("responses").path("200").path("content")
                .path("application/json").path("schema");
        assertTrue(getSchema.has("$ref"));
        assertSafeSchema(getSchema,openapi.path("components").path("schemas"),new HashSet<>());
        assertTrue(openapi.path("paths").path("/api/v1/cms/units").path("post")
            .path("requestBody").path("content").path("application/json").path("schema").has("$ref"));
    }
}
