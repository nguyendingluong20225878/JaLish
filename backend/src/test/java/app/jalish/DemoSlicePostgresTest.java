package app.jalish;

import app.jalish.application.DemoDependencyUnavailable;
import app.jalish.application.DemoProblem;
import app.jalish.application.DemoService;
import app.jalish.application.AuthService;
import app.jalish.application.AuthProblem;
import app.jalish.application.ContentService;
import app.jalish.infrastructure.AuthCryptography;
import app.jalish.application.DemoService.Attempt;
import app.jalish.application.DemoService.Profile;
import app.jalish.application.DemoService.Review;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DemoSlicePostgresTest {
    private static final UUID UNIT_REV=UUID.fromString("10000000-0000-4000-8000-000000000011");
    private static final UUID QUESTION=UUID.fromString("30000000-0000-4000-8000-000000000001");
    private static final UUID ANSWER=UUID.fromString("40000000-0000-4000-8000-000000000001");
    private static final UUID OTHER=UUID.fromString("40000000-0000-4000-8000-000000000002");
    private static final UUID PAIR=UUID.fromString("20000000-0000-4000-8000-000000000001");
    private static final UUID PAIR_REV=UUID.fromString("20000000-0000-4000-8000-000000000011");
    private static EmbeddedPostgres embedded;

    private static synchronized String testUrl() {
        String supplied=System.getenv("JALISH_TEST_DB_URL");
        if (supplied!=null && !supplied.isBlank()) return supplied;
        try {
            if (embedded==null) embedded=EmbeddedPostgres.builder().start();
            return embedded.getJdbcUrl("postgres","postgres");
        } catch (java.io.IOException ex) { throw new IllegalStateException("Could not start embedded PostgreSQL",ex); }
    }

    @AfterAll static void stopEmbedded() throws Exception { if (embedded!=null) embedded.close(); }

    @DynamicPropertySource
    static void dbProps(DynamicPropertyRegistry props) {
        props.add("spring.datasource.url",DemoSlicePostgresTest::testUrl);
        props.add("spring.datasource.username",()->System.getenv().getOrDefault("JALISH_TEST_DB_USER",System.getenv("JALISH_TEST_DB_URL")!=null?"jalish":"postgres"));
        props.add("spring.datasource.password",()->System.getenv().getOrDefault("JALISH_TEST_DB_PASSWORD",System.getenv("JALISH_TEST_DB_URL")!=null?"local_demo_only":"postgres"));
        props.add("jalish.demo.enabled",()->"true");
        props.add("jalish.auth.local-key",()->"true");
        props.add("jalish.content.local-publish-enabled",()->"true");
        props.add("jalish.auth.outbox-key",()->{
            byte[] key=new byte[32];new java.security.SecureRandom().nextBytes(key);
            return java.util.Base64.getEncoder().encodeToString(key);
        });
    }

    @Autowired DemoService service;
    @Autowired JdbcTemplate db;
    @Autowired MockMvc mvc;
    @Autowired AuthService auth;
    @Autowired AuthCryptography crypto;
    @Autowired ContentService content;

    private String authEmail() { return "auth-"+UUID.randomUUID()+"@example.invalid"; }
    private String verificationToken(String email) throws Exception {
        String payload=db.queryForObject("SELECT o.payload::text FROM outbox_messages o JOIN app_users u ON u.id=(o.payload->>'userId')::uuid WHERE u.normalized_email=? ORDER BY o.available_at DESC LIMIT 1",String.class,email);
        String id=db.queryForObject("SELECT o.id::text FROM outbox_messages o JOIN app_users u ON u.id=(o.payload->>'userId')::uuid WHERE u.normalized_email=? ORDER BY o.available_at DESC LIMIT 1",String.class,email);
        JsonNode node=new ObjectMapper().readTree(payload);
        return crypto.decrypt(new AuthCryptography.Encrypted(node.path("nonce").asText(),node.path("ciphertext").asText()),id);
    }
    private UUID verifiedUser() throws Exception {
        String email=authEmail();auth.register(email,"correct-password-fixture",UUID.randomUUID().toString());
        auth.verify(verificationToken(email));
        return db.queryForObject("SELECT id FROM app_users WHERE normalized_email=?",UUID.class,email);
    }

    @Test void registerOutboxVerifyResendExpiryAndRateUsePostgres() throws Exception {
        String email=authEmail(), ip=UUID.randomUUID().toString();
        auth.register(email,"correct-password-fixture",ip);
        UUID user=db.queryForObject("SELECT id FROM app_users WHERE normalized_email=?",UUID.class,email);
        assertEquals(1,db.queryForObject("SELECT count(*) FROM user_profiles WHERE user_id=?",Integer.class,user));
        assertEquals(1,db.queryForObject("SELECT count(*) FROM user_roles WHERE user_id=? AND role='learner'",Integer.class,user));
        String first=verificationToken(email);
        assertEquals(0,db.queryForObject("SELECT count(*) FROM account_tokens WHERE token_hash=?",Integer.class,first.getBytes()));
        auth.resend(email,ip);
        assertEquals(1,db.queryForObject("SELECT count(*) FROM app_users WHERE normalized_email=?",Integer.class,email));
        assertEquals("INVALID_TOKEN",assertThrows(AuthProblem.class,()->auth.verify(first)).code());
        String current=verificationToken(email);
        db.update("UPDATE account_tokens SET issued_at=now()-interval '2 days',expires_at=now()-interval '1 day' WHERE token_hash=?",crypto.hash(current));
        assertEquals("TOKEN_EXPIRED",assertThrows(AuthProblem.class,()->auth.verify(current)).code());
        auth.resend(email,ip);String latest=verificationToken(email);auth.verify(latest);auth.verify(latest);
        assertTrue(db.queryForObject("SELECT email_confirmed FROM app_users WHERE id=?",Boolean.class,user));
        auth.resend(email,ip);
        assertEquals("RATE_LIMITED",assertThrows(AuthProblem.class,()->auth.resend(email,ip)).code());
        String repeated=authEmail(), repeatedIp=UUID.randomUUID().toString();
        for (int i=0;i<3;i++) auth.register(repeated,"correct-password-fixture",repeatedIp);
        assertEquals("RATE_LIMITED",assertThrows(AuthProblem.class,
                ()->auth.register(repeated,"correct-password-fixture",repeatedIp)).code());
        assertEquals(1,db.queryForObject("SELECT count(*) FROM app_users WHERE normalized_email=?",Integer.class,repeated));
        String bad=authEmail(), badIp=UUID.randomUUID().toString();
        for(int i=0;i<5;i++) assertEquals("INVALID_CREDENTIALS",assertThrows(AuthProblem.class,
                ()->auth.login(bad,"wrong-password",badIp)).code());
        assertEquals("RATE_LIMITED",assertThrows(AuthProblem.class,
                ()->auth.login(bad,"wrong-password",badIp)).code());
    }

    @Test void registerFailureRollsBackUserProfileTokenAndOutbox() {
        String email=authEmail();
        db.execute("CREATE OR REPLACE FUNCTION auth_fail_outbox() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN RAISE EXCEPTION 'injected failure'; END $$");
        db.execute("CREATE TRIGGER auth_fail_outbox_insert BEFORE INSERT ON outbox_messages FOR EACH ROW EXECUTE FUNCTION auth_fail_outbox()");
        try { assertThrows(RuntimeException.class,()->auth.register(email,"correct-password-fixture",UUID.randomUUID().toString())); }
        finally { db.execute("DROP TRIGGER auth_fail_outbox_insert ON outbox_messages");db.execute("DROP FUNCTION auth_fail_outbox()"); }
        assertEquals(0,db.queryForObject("SELECT count(*) FROM app_users WHERE normalized_email=?",Integer.class,email));
    }

    @Test void refreshRotationReuseRevokesFamilyAndConcurrentRequestsHaveOneWinner() throws Exception {
        String email=authEmail();auth.register(email,"correct-password-fixture",UUID.randomUUID().toString());auth.verify(verificationToken(email));
        var login=auth.login(email,"correct-password-fixture",UUID.randomUUID().toString());
        var rotated=auth.refresh(login.refreshToken());assertNull(rotated.error());
        var reuse=auth.refresh(login.refreshToken());assertEquals("REFRESH_REUSED",reuse.error());
        assertEquals("INVALID_REFRESH",auth.refresh(rotated.session().refreshToken()).error());
        var again=auth.login(email,"correct-password-fixture",UUID.randomUUID().toString());
        CountDownLatch gate=new CountDownLatch(1);
        Callable<String> call=()->{gate.await(10,TimeUnit.SECONDS);var result=auth.refresh(again.refreshToken());return result.error()==null?"accepted":result.error();};
        try(var pool=Executors.newFixedThreadPool(2)) {
            Future<String> one=pool.submit(call),two=pool.submit(call);gate.countDown();
            var outcomes=java.util.List.of(one.get(15,TimeUnit.SECONDS),two.get(15,TimeUnit.SECONDS));
            assertTrue(outcomes.contains("accepted"));assertTrue(outcomes.contains("REFRESH_REUSED"));
        }
        auth.logout(again.refreshToken());
    }

    private ContentService.Create pairInput() {
        String suffix=UUID.randomUUID().toString();
        return new ContentService.Create("student-"+suffix,"学生-"+suffix,"noun","a person studying at a school",
                "student in a school setting","student","学生","がくせい","school context",
                "I am a student.","私は学生です。","She is a student.","彼女は学生です。",
                "original",null,"JaLish test fixture",null,"fixture-only");
    }
    @Test void contentRequiresIndependentPublisherAndPublicOnlySeesPublished() throws Exception {
        UUID editor=verifiedUser(),publisher=verifiedUser();
        db.update("INSERT INTO user_roles(user_id,role) VALUES (?,'editor')",editor);
        db.update("INSERT INTO user_roles(user_id,role) VALUES (?,'publisher')",publisher);
        db.update("INSERT INTO user_roles(user_id,role) VALUES (?,'publisher')",editor);
        var draft=content.create(editor,pairInput());
        assertThrows(AuthProblem.class,()->content.detail(draft.pairId()));
        assertTrue(content.search("学生",null,20).stream().noneMatch(pair->pair.pairId().equals(draft.pairId())));
        var review=content.submit(editor,draft.revisionId(),draft.version());
        assertEquals("SELF_APPROVAL_FORBIDDEN",assertThrows(AuthProblem.class,
                ()->content.approve(editor,draft.revisionId(),review.version(),true)).code());
        var approved=content.approve(publisher,draft.revisionId(),review.version(),true);
        assertThrows(AuthProblem.class,()->content.detail(draft.pairId()));
        var published=content.publish(publisher,draft.revisionId(),approved.version());
        assertEquals("published",published.status());
        assertEquals("学生",content.detail(draft.pairId()).displayJapanese());
        assertTrue(content.search("学生",null,20).stream().anyMatch(pair->pair.pairId().equals(draft.pairId())));
        assertEquals("STALE_PUBLICATION",assertThrows(AuthProblem.class,
                ()->content.publish(publisher,draft.revisionId(),approved.version())).code());
        mvc.perform(get("/api/v1/pairs/"+draft.pairId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.displayJapanese").value("学生"));
        mvc.perform(get("/api/v1/vocabulary?query=学生")).andExpect(status().isOk());
        assertTrue(content.search("学生",draft.pairId(),20).stream().noneMatch(pair->pair.pairId().equals(draft.pairId())));
        db.update("UPDATE learning_pairs SET archived_at=now() WHERE id=?",draft.pairId());
        mvc.perform(get("/api/v1/pairs/"+draft.pairId())).andExpect(status().isNotFound());
        assertTrue(content.search("学生",null,20).stream().noneMatch(pair->pair.pairId().equals(draft.pairId())));
    }

    @Test void contentPublishRollbackAndVersionRace() throws Exception {
        UUID editor=verifiedUser(),publisher=verifiedUser();
        db.update("INSERT INTO user_roles(user_id,role) VALUES (?,'editor')",editor);
        db.update("INSERT INTO user_roles(user_id,role) VALUES (?,'publisher')",publisher);
        var draft=content.create(editor,pairInput());
        assertEquals("FORBIDDEN",assertThrows(AuthProblem.class,()->content.review(verifiedUser(),draft.revisionId())).code());
        assertEquals("draft",content.review(editor,draft.revisionId()).draft().status());
        var submitted=content.submit(editor,draft.revisionId(),0);
        var approved=content.approve(publisher,draft.revisionId(),submitted.version(),true);
        db.execute("CREATE OR REPLACE FUNCTION fail_current_revision() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN RAISE EXCEPTION 'injected failure'; END $$");
        db.execute("CREATE TRIGGER fail_current_revision_update BEFORE UPDATE OF current_revision_id ON learning_pairs FOR EACH ROW EXECUTE FUNCTION fail_current_revision()");
        try { assertThrows(RuntimeException.class,()->content.publish(publisher,draft.revisionId(),approved.version())); }
        finally { db.execute("DROP TRIGGER fail_current_revision_update ON learning_pairs");db.execute("DROP FUNCTION fail_current_revision()"); }
        assertEquals("approved",content.review(publisher,draft.revisionId()).draft().status());
        assertThrows(AuthProblem.class,()->content.detail(draft.pairId()));
        CountDownLatch gate=new CountDownLatch(1);
        Callable<String> call=()->{gate.await(10,TimeUnit.SECONDS);try {content.publish(publisher,draft.revisionId(),approved.version());return "published";}
            catch(AuthProblem ex){return ex.code();}};
        try(var pool=Executors.newFixedThreadPool(2)) {
            Future<String> one=pool.submit(call),two=pool.submit(call);gate.countDown();
            var outcomes=java.util.List.of(one.get(15,TimeUnit.SECONDS),two.get(15,TimeUnit.SECONDS));
            assertTrue(outcomes.contains("published"));assertTrue(outcomes.contains("STALE_PUBLICATION"));
        }
        assertEquals(1,db.queryForObject("SELECT count(*) FROM learning_pairs WHERE id=? AND current_revision_id=?",Integer.class,draft.pairId(),draft.revisionId()));
    }

    @Test void browserCsrfCookieJwtAndMeOwnership() throws Exception {
        String email=authEmail(),body="{\"email\":\""+email+"\",\"password\":\"correct-password-fixture\",\"role\":\"admin\"}";
        mvc.perform(post("/api/v1/auth/register").contentType("application/json").content(body))
                .andExpect(status().isForbidden());
        String csrfJson=mvc.perform(get("/api/v1/auth/csrf")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String csrf=new ObjectMapper().readTree(csrfJson).path("token").asText();
        jakarta.servlet.http.Cookie csrfCookie=new jakarta.servlet.http.Cookie("XSRF-TOKEN",csrf);
        mvc.perform(post("/api/v1/auth/register").cookie(csrfCookie).header("X-XSRF-TOKEN",csrf)
                .contentType("application/json").content(body)).andExpect(status().isAccepted());
        auth.verify(verificationToken(email));
        var response=mvc.perform(post("/api/v1/auth/login").cookie(csrfCookie).header("X-XSRF-TOKEN",csrf)
                .contentType("application/json").content(body)).andExpect(status().isOk()).andReturn().getResponse();
        JsonNode access=new ObjectMapper().readTree(response.getContentAsString());
        assertFalse(response.getContentAsString().contains("refreshToken"));
        String bearer="Bearer "+access.path("accessToken").asText();
        assertNotNull(response.getCookie("jalish_refresh"));
        UUID owner=db.queryForObject("SELECT id FROM app_users WHERE normalized_email=?",UUID.class,email);
        assertEquals(1,db.queryForObject("SELECT count(*) FROM user_roles WHERE user_id=? AND role='learner'",Integer.class,owner));
        assertEquals(0,db.queryForObject("SELECT count(*) FROM user_roles WHERE user_id=? AND role='admin'",Integer.class,owner));
        mvc.perform(get("/api/v1/users/me").header("Authorization",bearer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(owner.toString()));
        mvc.perform(put("/api/v1/users/me").header("Authorization",bearer)
                .contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/users/me").cookie(csrfCookie).header("X-XSRF-TOKEN",csrf).header("Authorization",bearer)
                .contentType("application/json").content("{\"knownLanguage\":\"en\",\"targetLanguage\":\"ja\",\"englishLevel\":\"A2\",\"japaneseLevel\":\"N5\",\"timezone\":\"Asia/Ho_Chi_Minh\",\"dailyGoalMinutes\":15,\"version\":0}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(1));
        for (String invalid:List.of("\"englishLevel\":\"unknown\"", "\"japaneseLevel\":\"N6\"",
                "\"englishLevel\":\"\"", "\"timezone\":\"+02:00\"")) {
            String profile="{\"knownLanguage\":\"en\",\"targetLanguage\":\"ja\",\"englishLevel\":\"A2\",\"japaneseLevel\":\"N5\",\"timezone\":\"Asia/Ho_Chi_Minh\",\"dailyGoalMinutes\":15,\"version\":1}";
            profile=profile.replace(invalid.startsWith("\"japaneseLevel") ? "\"japaneseLevel\":\"N5\"" :
                    invalid.startsWith("\"timezone") ? "\"timezone\":\"Asia/Ho_Chi_Minh\"" : "\"englishLevel\":\"A2\"", invalid);
            mvc.perform(put("/api/v1/users/me").cookie(csrfCookie).header("X-XSRF-TOKEN",csrf).header("Authorization",bearer)
                    .contentType("application/json").content(profile)).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_PROFILE"));
            assertEquals(1,db.queryForObject("SELECT version FROM user_profiles WHERE user_id=?",Integer.class,owner));
        }
        assertThrows(DataIntegrityViolationException.class,()->db.update("UPDATE user_profiles SET english_level='unknown' WHERE user_id=?",owner));
        assertThrows(DataIntegrityViolationException.class,()->db.update("UPDATE user_profiles SET japanese_level='N6' WHERE user_id=?",owner));
        mvc.perform(put("/api/v1/users/me").cookie(csrfCookie).header("X-XSRF-TOKEN",csrf).header("Authorization",bearer)
                .contentType("application/json").content("{\"knownLanguage\":\"en\",\"targetLanguage\":\"ja\",\"englishLevel\":null,\"japaneseLevel\":null,\"timezone\":\"Asia/Ho_Chi_Minh\",\"dailyGoalMinutes\":15,\"version\":1}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(2))
                .andExpect(jsonPath("$.englishLevel").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.japaneseLevel").value(org.hamcrest.Matchers.nullValue()));
        assertEquals(2,db.queryForObject("SELECT version FROM user_profiles WHERE user_id=?",Integer.class,owner));
        assertEquals(0,db.queryForObject("SELECT count(*) FROM user_profiles WHERE user_id=? AND (english_level IS NOT NULL OR japanese_level IS NOT NULL)",Integer.class,owner));
        mvc.perform(put("/api/v1/users/me").cookie(csrfCookie).header("X-XSRF-TOKEN",csrf).header("Authorization",bearer)
                .contentType("application/json").content("{\"knownLanguage\":\"en\",\"targetLanguage\":\"ja\",\"englishLevel\":null,\"japaneseLevel\":null,\"timezone\":\"Asia/Ho_Chi_Minh\",\"dailyGoalMinutes\":15,\"version\":1}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("STALE_PROFILE"));
    }

    @Test void healthReportsLiveAndReadyWithPostgres() throws Exception {
        mvc.perform(get("/health/live")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("live"));
        mvc.perform(get("/health/ready")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ready"));
    }

    @Test void requestIdCorrelatesErrorBodiesAndSecurityRejections() throws Exception {
        var demo=mvc.perform(get("/api/v1/demo/unit")).andExpect(status().isUnauthorized()).andReturn().getResponse();
        var content=mvc.perform(get("/api/v1/pairs/"+UUID.randomUUID())).andExpect(status().isNotFound()).andReturn().getResponse();
        var security=mvc.perform(get("/api/v1/users/me")).andExpect(status().isUnauthorized()).andReturn().getResponse();
        String csrf=new ObjectMapper().readTree(mvc.perform(get("/api/v1/auth/csrf"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("token").asText();
        var auth=mvc.perform(post("/api/v1/auth/register")
                .cookie(new jakarta.servlet.http.Cookie("XSRF-TOKEN",csrf)).header("X-XSRF-TOKEN",csrf)
                .contentType("application/json").content("{\"email\":\"invalid\",\"password\":\"correct-password-fixture\"}"))
                .andExpect(status().isBadRequest()).andReturn().getResponse();
        for (var response:List.of(demo,content,auth)) {
            String header=response.getHeader("X-Request-Id");
            assertNotNull(header);
            assertEquals(header,new ObjectMapper().readTree(response.getContentAsString()).path("requestId").asText());
            UUID.fromString(header);
        }
        assertNotNull(security.getHeader("X-Request-Id"));
        UUID.fromString(security.getHeader("X-Request-Id"));
        assertNotEquals(demo.getHeader("X-Request-Id"),content.getHeader("X-Request-Id"));
    }

    @Test void openApiContainsImplementedDemoRoutes() throws Exception {
        String json=mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(json.contains("/api/v1/demo/attempts"));
        assertTrue(json.contains("/api/v1/demo/reviews"));
        assertTrue(json.contains("/api/v1/auth/register"));
        assertTrue(json.contains("/api/v1/auth/refresh"));
        assertTrue(json.contains("/api/v1/users/me"));
        assertTrue(json.contains("/api/v1/cms/revisions/{id}/approve"));
        assertTrue(json.contains("/api/v1/vocabulary"));
        assertFalse(json.contains("refreshToken"));
        assertFalse(json.contains("local_demo_only"));
        JsonNode docs = new ObjectMapper().readTree(json);
        JsonNode unavailable = docs.path("paths").path("/api/v1/demo/reviews")
                .path("post").path("responses").path("503");
        assertEquals("Temporary database dependency failure", unavailable.path("description").asText());
        assertEquals("#/components/schemas/ApiErrorResponse",
                unavailable.path("content").path("application/json").path("schema").path("$ref").asText());
        JsonNode profile = docs.path("components").path("schemas").path("ProfileUpdateRequest").path("properties");
        assertEquals("A2", profile.path("englishLevel").path("enum").get(0).asText());
        assertTrue(profile.path("englishLevel").path("type").toString().contains("\"null\""));
        assertEquals("N5", profile.path("japaneseLevel").path("enum").get(0).asText());
        assertTrue(profile.path("japaneseLevel").path("type").toString().contains("\"null\""));
    }

    @Test void httpUnitOmitsAnswersUntilAttempt() throws Exception {
        String cookieHeader=mvc.perform(post("/api/v1/demo/sessions").header("X-JaLish-Demo","1").contentType("application/json").content("{}"))
                .andExpect(status().isOk()).andReturn().getResponse().getHeader("Set-Cookie");
        assertNotNull(cookieHeader);
        jakarta.servlet.http.Cookie cookie=new jakarta.servlet.http.Cookie("jalish_demo",cookieHeader.split("[=;]")[1]);
        mvc.perform(put("/api/v1/demo/profile").cookie(cookie).header("X-JaLish-Demo","1")
                .contentType("application/json").content("{\"knownLanguage\":\"en\",\"targetLanguage\":\"ja\",\"knownLevel\":\"A2\",\"targetLevel\":\"N5\"}"))
                .andExpect(status().isOk());
        String unitJson=mvc.perform(get("/api/v1/demo/unit").cookie(cookie)).andExpect(status().isOk())
                .andExpect(jsonPath("$.unit.question.options.length()").value(3))
                .andReturn().getResponse().getContentAsString();
        assertFalse(unitJson.contains("isCorrect"));
        assertFalse(unitJson.contains("correctOptionId"));
        mvc.perform(post("/api/v1/demo/attempts").cookie(cookie).header("X-JaLish-Demo","1")
                .contentType("application/json").content("{\"attemptId\":\""+UUID.randomUUID()+"\",\"unitRevisionId\":\""+UNIT_REV+"\",\"questionId\":\""+QUESTION+"\",\"optionId\":\""+ANSWER+"\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.correctOptionId").value(ANSWER.toString()));
        mvc.perform(get("/api/v1/demo/reviews?direction=en_to_ja").cookie(cookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.cards.length()").value(2));
    }

    private UUID learnerWithAttempt() {
        UUID learner=service.newSession().learnerId();
        service.saveProfile(learner,new Profile("en","ja","A2","N5"));
        service.submit(learner,new Attempt(UUID.randomUUID(),QUESTION,ANSWER,UNIT_REV));
        return learner;
    }

    @Test void attemptRetryHasOneRowAndCannotChangePayload() {
        UUID learner=service.newSession().learnerId();
        service.saveProfile(learner,new Profile("en","ja","A2","N5"));
        UUID id=UUID.randomUUID();
        Map<String,Object> first=service.submit(learner,new Attempt(id,QUESTION,ANSWER,UNIT_REV));
        Map<String,Object> retry=service.submit(learner,new Attempt(id,QUESTION,ANSWER,UNIT_REV));
        assertEquals(first,retry);
        assertEquals(1,db.queryForObject("SELECT count(*) FROM demo_attempts WHERE learner_id=? AND attempt_id=?",Integer.class,learner,id));
        DemoProblem conflict=assertThrows(DemoProblem.class,()->service.submit(learner,new Attempt(id,QUESTION,OTHER,UNIT_REV)));
        assertEquals(HttpStatus.CONFLICT.value(),conflict.status());
    }

    @Test void reviewRetryVersionAndDirectionAreIndependent() {
        UUID learner=learnerWithAttempt();
        UUID id=UUID.randomUUID();
        Review event=new Review(id,PAIR,PAIR_REV,"en_to_ja",0,3);
        Map<String,Object> first=service.review(learner,event);
        assertEquals(first,service.review(learner,event));
        assertEquals(1,db.queryForObject("SELECT count(*) FROM demo_review_events WHERE learner_id=? AND event_id=?",Integer.class,learner,id));
        assertEquals(1L,db.queryForObject("SELECT version FROM demo_schedules WHERE learner_id=? AND pair_id=? AND direction='en_to_ja'",Long.class,learner,PAIR));
        assertEquals(0L,db.queryForObject("SELECT version FROM demo_schedules WHERE learner_id=? AND pair_id=? AND direction='ja_to_en'",Long.class,learner,PAIR));
        assertEquals("EVENT_ID_REUSED",assertThrows(DemoProblem.class,()->service.review(learner,new Review(id,PAIR,PAIR_REV,"en_to_ja",0,4))).code());
        assertEquals("STALE_REVIEW",assertThrows(DemoProblem.class,()->service.review(learner,new Review(UUID.randomUUID(),PAIR,PAIR_REV,"en_to_ja",0,3))).code());
    }

    @Test void otherLearnerCannotReadOrWriteSchedule() {
        UUID owner=learnerWithAttempt();
        UUID stranger=service.newSession().learnerId();
        service.saveProfile(stranger,new Profile("en","ja","A2","N5"));
        assertTrue(((java.util.List<?>)service.reviews(stranger,"en_to_ja").get("cards")).isEmpty());
        DemoProblem failure=assertThrows(DemoProblem.class,()->service.review(stranger,new Review(UUID.randomUUID(),PAIR,PAIR_REV,"en_to_ja",0,3)));
        assertEquals(HttpStatus.NOT_FOUND.value(),failure.status());
        assertEquals(0,db.queryForObject("SELECT count(*) FROM demo_review_events WHERE learner_id=?",Integer.class,stranger));
        assertEquals(0L,db.queryForObject("SELECT version FROM demo_schedules WHERE learner_id=? AND pair_id=? AND direction='en_to_ja'",Long.class,owner,PAIR));
    }

    @Test void concurrentReviewsOfSameBaseVersionCommitOnlyOnce() throws Exception {
        UUID learner=learnerWithAttempt();
        CountDownLatch gate=new CountDownLatch(1);
        Callable<String> send=()->{
            gate.await(10,TimeUnit.SECONDS);
            try {
                service.review(learner,new Review(UUID.randomUUID(),PAIR,PAIR_REV,"en_to_ja",0,3));
                return "accepted";
            } catch (DemoProblem ex) { return ex.code(); }
        };
        try (var pool=Executors.newFixedThreadPool(2)) {
            Future<String> one=pool.submit(send), two=pool.submit(send);
            gate.countDown();
            java.util.List<String> outcomes=java.util.List.of(one.get(15,TimeUnit.SECONDS),two.get(15,TimeUnit.SECONDS));
            assertTrue(outcomes.contains("accepted"));
            assertTrue(outcomes.contains("STALE_REVIEW"));
        }
        assertEquals(1,db.queryForObject("SELECT count(*) FROM demo_review_events WHERE learner_id=? AND pair_id=? AND direction='en_to_ja'",Integer.class,learner,PAIR));
        assertEquals(1L,db.queryForObject("SELECT version FROM demo_schedules WHERE learner_id=? AND pair_id=? AND direction='en_to_ja'",Long.class,learner,PAIR));
    }

    @Test void databaseFailureRollsBackEventAndSchedule() {
        UUID learner=learnerWithAttempt();
        UUID id=UUID.randomUUID();
        db.execute("CREATE OR REPLACE FUNCTION demo_reject_schedule_update() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN RAISE EXCEPTION 'injected failure'; END $$");
        db.execute("CREATE TRIGGER demo_fail_update BEFORE UPDATE ON demo_schedules FOR EACH ROW EXECUTE FUNCTION demo_reject_schedule_update()");
        try {
            RuntimeException failure=assertThrows(RuntimeException.class,
                    ()->service.review(learner,new Review(id,PAIR,PAIR_REV,"en_to_ja",0,3)));
            assertFalse(failure instanceof DemoDependencyUnavailable);
        } finally {
            db.execute("DROP TRIGGER IF EXISTS demo_fail_update ON demo_schedules");
            db.execute("DROP FUNCTION IF EXISTS demo_reject_schedule_update()");
        }
        assertEquals(0,db.queryForObject("SELECT count(*) FROM demo_review_events WHERE learner_id=? AND event_id=?",Integer.class,learner,id));
        assertEquals(0L,db.queryForObject("SELECT version FROM demo_schedules WHERE learner_id=? AND pair_id=? AND direction='en_to_ja'",Long.class,learner,PAIR));
    }

    private UUID schemaUser(String label) {
        UUID id=UUID.randomUUID();
        db.update("INSERT INTO app_users(id,normalized_email,password_hash) VALUES (?,?,?)",
                id,label+"-"+id+"@example.invalid","{bcrypt}test-fixture-only");
        return id;
    }

    @Test void identitySchemaRejectsDuplicateEmailAndUnsafeTokenRows() {
        UUID user=schemaUser("identity");
        String email=db.queryForObject("SELECT normalized_email FROM app_users WHERE id=?",String.class,user);
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "INSERT INTO app_users(id,normalized_email,password_hash) VALUES (?,?,?)",
                UUID.randomUUID(),email,"{bcrypt}test-fixture-only"));
        db.update("INSERT INTO user_roles(user_id,role) VALUES (?,?)",user,"learner");
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "INSERT INTO user_roles(user_id,role) VALUES (?,?)",user,"superuser"));
        byte[] digest=new byte[32];
        digest[0]=42;
        db.update("INSERT INTO account_tokens(id,user_id,purpose,token_hash,issued_at,expires_at) VALUES (?,?,?,?,now(),now()+interval '1 day')",
                UUID.randomUUID(),user,"verify_email",digest);
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "INSERT INTO account_tokens(id,user_id,purpose,token_hash,issued_at,expires_at) VALUES (?,?,?,?,now(),now()+interval '1 day')",
                UUID.randomUUID(),user,"verify_email",digest));
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "INSERT INTO refresh_sessions(id,user_id,family_id,token_hash,issued_at,expires_at) VALUES (?,?,?,?,now(),now())",
                UUID.randomUUID(),user,UUID.randomUUID(),new byte[32]));
    }

    @Test void contentSchemaGuardsLanguagesApprovalAndPublishedSnapshot() {
        UUID editor=schemaUser("editor"), publisher=schemaUser("publisher");
        UUID source=UUID.randomUUID(), enLexeme=UUID.randomUUID(), jaLexeme=UUID.randomUUID();
        UUID enSense=UUID.randomUUID(), jaSense=UUID.randomUUID(), pair=UUID.randomUUID(), revision=UUID.randomUUID();
        UUID example=UUID.randomUUID();
        db.update("INSERT INTO content_sources(id,kind,author_name,license_code) VALUES (?,'original','JaLish test fixture','fixture-only')",source);
        db.update("INSERT INTO lexemes(id,language_code,lemma,normalized_lemma,part_of_speech) VALUES (?,'en','student','student','noun')",enLexeme);
        db.update("INSERT INTO lexemes(id,language_code,lemma,normalized_lemma,part_of_speech) VALUES (?,'ja','学生','学生','noun')",jaLexeme);
        db.update("INSERT INTO senses(id,lexeme_id,definition_en) VALUES (?,?,?)",enSense,enLexeme,"a person studying at a school");
        db.update("INSERT INTO senses(id,lexeme_id,definition_en) VALUES (?,?,?)",jaSense,jaLexeme,"student in the context of school attendance");
        db.update("INSERT INTO learning_pairs(id,logical_key) VALUES (?,?)",pair,"fixture-"+pair);
        String insert="INSERT INTO pair_revisions(id,pair_id,revision_no,en_sense_id,ja_sense_id,display_en,display_ja,reading_ja,definition_en,usage_note_en,context_en,context_ja,source_id,license_code,created_by) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        assertThrows(DataIntegrityViolationException.class,()->db.update(insert,
                UUID.randomUUID(),pair,1,jaSense,enSense,"student","学生","がくせい","student","school","I am a student.","私は学生です。",source,"fixture-only",editor));
        db.update(insert,revision,pair,1,enSense,jaSense,"student","学生","がくせい","student","school","I am a student.","私は学生です。",source,"fixture-only",editor);
        db.update("INSERT INTO example_pairs(id,pair_revision_id,english_sentence,japanese_sentence) VALUES (?,?,?,?)",
                example,revision,"I am a student.","私は学生です。");
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "UPDATE pair_revisions SET status='published',reviewed_by=?,published_at=now() WHERE id=?",publisher,revision));
        db.update("UPDATE pair_revisions SET status='in_review',version=version+1 WHERE id=?",revision);
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "UPDATE pair_revisions SET status='approved',reviewed_by=? WHERE id=?",editor,revision));
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "UPDATE pair_revisions SET status='approved',reviewed_by=? WHERE id=?",publisher,revision));
        db.update("UPDATE content_sources SET rights_confirmed_by=? WHERE id=?",publisher,source);
        db.update("UPDATE pair_revisions SET status='approved',reviewed_by=?,version=version+1 WHERE id=?",publisher,revision);
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "UPDATE example_pairs SET english_sentence='changed' WHERE id=?",example));
        db.update("UPDATE pair_revisions SET status='published',published_at=now(),version=version+1 WHERE id=?",revision);
        db.update("UPDATE learning_pairs SET current_revision_id=? WHERE id=?",revision,pair);
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "UPDATE pair_revisions SET display_en='changed' WHERE id=?",revision));
        assertThrows(DataIntegrityViolationException.class,()->db.update("DELETE FROM example_pairs WHERE id=?",example));
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "UPDATE content_sources SET license_code='changed' WHERE id=?",source));
        UUID otherPair=UUID.randomUUID();
        db.update("INSERT INTO learning_pairs(id,logical_key) VALUES (?,?)",otherPair,"fixture-"+otherPair);
        assertThrows(DataIntegrityViolationException.class,()->db.update(
                "UPDATE learning_pairs SET current_revision_id=? WHERE id=?",revision,otherPair));
    }
}
