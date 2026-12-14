package app.jalish;

import app.jalish.application.AuthProblem;
import app.jalish.application.AuthService;
import app.jalish.application.ContentService;
import app.jalish.application.LearningAttemptService;
import app.jalish.application.LearningContentService;
import app.jalish.application.LearningContentService.AuthoredText;
import app.jalish.application.LearningContentService.Create;
import app.jalish.application.LearningContentService.OptionInput;
import app.jalish.infrastructure.JdbcLearningAttemptService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import jakarta.servlet.http.Cookie;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * POST attempt/progress on real PostgreSQL (ADR 0006 2A/3A). Fixture content is published only in this
 * test's own database; it is not learner content and never reaches a real catalog.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class LearningAttemptPostgresTest {
    private static EmbeddedPostgres embedded;
    private static String createdDatabase;
    private static final ObjectMapper JSON=new ObjectMapper();

    private static String dbUser() {
        return System.getenv().getOrDefault("JALISH_TEST_DB_USER",System.getenv("JALISH_TEST_DB_URL")!=null?"jalish":"postgres");
    }
    private static String dbPassword() {
        return System.getenv().getOrDefault("JALISH_TEST_DB_PASSWORD",
            System.getenv("JALISH_TEST_DB_URL")!=null?"local_demo_only":"postgres");
    }
    /** CI shares one database between test classes; this class publishes the single unit slug, so it gets its own. */
    private static synchronized String testUrl() {
        String supplied=System.getenv("JALISH_TEST_DB_URL");
        try {
            if (supplied!=null && !supplied.isBlank()) {
                if (createdDatabase==null) {
                    String name="jalish_attempt_"+UUID.randomUUID().toString().replace("-","");
                    try (var connection=DriverManager.getConnection(supplied,dbUser(),dbPassword());
                         var statement=connection.createStatement()) { statement.execute("CREATE DATABASE "+name); }
                    createdDatabase=name;
                }
                return supplied.replaceFirst("/[^/?]+(?=\\?|$)","/"+createdDatabase);
            }
            if (embedded==null) embedded=EmbeddedPostgres.builder().start();
            return embedded.getJdbcUrl("postgres","postgres");
        } catch(Exception ex) { throw new IllegalStateException("Could not prepare PostgreSQL",ex); }
    }
    @AfterAll static void stopDatabase() throws Exception {
        if (embedded!=null) embedded.close();
        if (createdDatabase!=null) {
            try (var connection=DriverManager.getConnection(System.getenv("JALISH_TEST_DB_URL"),dbUser(),dbPassword());
                 var statement=connection.createStatement()) {
                statement.execute("DROP DATABASE IF EXISTS "+createdDatabase+" WITH (FORCE)");
            } catch(Exception ignored) { /* best effort; CI service containers are discarded */ }
        }
    }
    @DynamicPropertySource
    static void dbProps(DynamicPropertyRegistry props) {
        props.add("spring.datasource.url",LearningAttemptPostgresTest::testUrl);
        props.add("spring.datasource.username",LearningAttemptPostgresTest::dbUser);
        props.add("spring.datasource.password",LearningAttemptPostgresTest::dbPassword);
        props.add("jalish.auth.local-key",()->"true");
        props.add("jalish.content.local-publish-enabled",()->"true");
        props.add("jalish.learning.local-publish-enabled",()->"true");
        props.add("jalish.auth.outbox-key",()->{
            byte[] key=new byte[32];new java.security.SecureRandom().nextBytes(key);
            return java.util.Base64.getEncoder().encodeToString(key);
        });
    }
    @Autowired JdbcTemplate db;
    @Autowired DataSource dataSource;
    @Autowired PlatformTransactionManager transactions;
    @Autowired ContentService pairs;
    @Autowired LearningContentService learning;
    @Autowired AuthService auth;
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder passwords;

    record Fixture(UUID unitId,UUID unitRevisionId,UUID activityId,UUID activityRevisionId,UUID pairId,
                   UUID pairRevisionId,UUID correctOptionId,UUID wrongOptionId) {}
    record Reply(int status,JsonNode body,String cacheControl) {}
    private static Fixture fixture;

    private UUID actor(String... roles) {
        UUID user=UUID.randomUUID();
        db.update("INSERT INTO app_users(id,normalized_email,password_hash,email_confirmed) VALUES (?,?,?,true)",
            user,email(user),passwords.encode("fixture-password-only"));
        for (String role:roles) db.update("INSERT INTO user_roles(user_id,role) VALUES (?,?)",user,role);
        return user;
    }
    private static String email(UUID user) { return "fixture-"+user+"@example.invalid"; }
    private UUID learner() {
        UUID user=actor("learner");
        db.update("INSERT INTO user_profiles(user_id) VALUES (?)",user);
        auth.updateMe(user,new AuthService.ProfileUpdate("en","ja",null,null,"Asia/Tokyo",15,0));
        return user;
    }
    private String token(UUID user) {
        return auth.login(email(user),"fixture-password-only","fixture-"+user).accessToken();
    }
    private static AuthoredText original(String text) {
        return new AuthoredText(text,"JaLish fixture author","original","self-authored fixture; no external source",
            "author-owned test fixture","fixture-only","JaLish test fixture");
    }

    /** Publishes the test-only fixture once per test database through the real CMS guards. */
    private synchronized Fixture fixture() {
        if (fixture!=null) return fixture;
        UUID editor=actor("editor"),publisher=actor("publisher");
        String suffix=UUID.randomUUID().toString();
        var pair=pairs.create(editor,new ContentService.Create("student-"+suffix,"学生-"+suffix,"noun",
            "a person studying at a school","student in a school setting","student","学生","がくせい",
            "school context","I am a student.","私は学生です。","She is a student.","彼女は学生です。",
            "original",null,"JaLish test fixture",null,"fixture-only"));
        var pairReview=pairs.submit(editor,pair.revisionId(),pair.version());
        var pairApproved=pairs.approve(publisher,pair.revisionId(),pairReview.version(),true);
        pairs.publish(publisher,pair.revisionId(),pairApproved.version());
        var draft=learning.create(editor,new Create(original("Self-introduction"),
            original("Introduce yourself in Japanese"),
            original("Choose the natural Japanese sentence for: I am a student."),
            original("Use は to mark the topic and です for a polite statement."),pair.revisionId(),
            List.of(new OptionInput(original("私は学生です。"),true),new OptionInput(original("私は先生です。"),false))));
        var submitted=learning.submit(editor,draft.unitRevisionId(),draft.version());
        var approved=learning.approve(publisher,draft.unitRevisionId(),submitted.version(),true);
        learning.publish(publisher,draft.unitRevisionId(),approved.version());
        var published=learning.published();
        var options=learning.review(editor,draft.unitRevisionId()).options();
        UUID correct=options.stream().filter(LearningContentService.ReviewOption::correct).findFirst().orElseThrow().id();
        UUID wrong=options.stream().filter(option->!option.correct()).findFirst().orElseThrow().id();
        fixture=new Fixture(published.unitId(),published.unitRevisionId(),published.activityId(),
            published.activityRevisionId(),pair.pairId(),pair.revisionId(),correct,wrong);
        return fixture;
    }

    private Map<String,Object> payload(UUID attemptId,UUID option,long baseVersion) {
        Fixture f=fixture();
        var body=new LinkedHashMap<String,Object>();
        body.put("attemptId",attemptId);body.put("unitRevisionId",f.unitRevisionId());
        body.put("activityRevisionId",f.activityRevisionId());body.put("pairRevisionId",f.pairRevisionId());
        body.put("selectedOptionId",option);body.put("baseVersion",baseVersion);
        return body;
    }
    private Reply send(String bearer,String activityPath,String rawBody) throws Exception {
        var request=post("/api/v1/learning/activities/"+activityPath+"/attempts")
            .cookie(new Cookie("XSRF-TOKEN","fixture-csrf")).header("X-XSRF-TOKEN","fixture-csrf")
            .contentType(MediaType.APPLICATION_JSON).content(rawBody);
        if (bearer!=null) request.header("Authorization","Bearer "+bearer);
        var response=mvc.perform(request).andReturn().getResponse();
        String content=response.getContentAsString();
        return new Reply(response.getStatus(),content.isBlank()?JSON.createObjectNode():JSON.readTree(content),
            response.getHeader("Cache-Control"));
    }
    private Reply submit(String bearer,Map<String,Object> body) throws Exception {
        return send(bearer,fixture().activityId().toString(),JSON.writeValueAsString(body));
    }
    private JsonNode expect(Reply reply,int status,String code) {
        assertEquals(status,reply.status(),()->"Unexpected response "+reply.body());
        assertEquals("no-store",reply.cacheControl());
        if (code!=null) {
            assertEquals(code,reply.body().path("code").asText());
            assertTrue(reply.body().has("requestId"));
        }
        return reply.body();
    }
    private JsonNode unitGet(String bearer) throws Exception {
        var response=mvc.perform(get("/api/v1/learning/units/self-introduction")
            .header("Authorization","Bearer "+bearer)).andReturn().getResponse();
        assertEquals(200,response.getStatus());
        return JSON.readTree(response.getContentAsString());
    }
    private int attempts(UUID user) {
        return db.queryForObject("SELECT count(*) FROM learning_attempts WHERE user_id=?",Integer.class,user);
    }
    private int answers(UUID user) {
        return db.queryForObject("""
            SELECT count(*) FROM learning_attempt_answers a JOIN learning_attempts t ON t.id=a.attempt_row_id
            WHERE t.user_id=?""",Integer.class,user);
    }
    private int progressRows(UUID user) {
        return db.queryForObject("SELECT count(*) FROM learning_progress WHERE user_id=?",Integer.class,user);
    }
    private long version(UUID user) {
        return db.queryForObject("SELECT version FROM learning_progress WHERE user_id=?",Long.class,user);
    }
    private static UUID v4() { return UUID.randomUUID(); }

    @Test void authProfileAndValidationRejectWithoutWriting() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        var body=payload(v4(),f.correctOptionId(),0);

        assertEquals("UNAUTHORIZED",submit(null,body).body().path("code").asText());
        assertEquals(401,submit(null,body).status());
        assertEquals(401,submit("not-a-jwt",body).status());
        var noCsrf=mvc.perform(post("/api/v1/learning/activities/"+f.activityId()+"/attempts")
            .header("Authorization","Bearer "+bearer).contentType(MediaType.APPLICATION_JSON)
            .content(JSON.writeValueAsString(body))).andReturn().getResponse();
        assertEquals(403,noCsrf.getStatus());

        UUID editor=actor("editor");
        expect(submit(token(editor),body),403,"FORBIDDEN");
        UUID noProfile=actor("learner");
        expect(submit(token(noProfile),body),403,"PROFILE_INCOMPLETE");
        UUID reverse=actor("learner");
        db.update("INSERT INTO user_profiles(user_id) VALUES (?)",reverse);
        auth.updateMe(reverse,new AuthService.ProfileUpdate("ja","en",null,null,"Asia/Tokyo",15,0));
        expect(submit(token(reverse),body),403,"DIRECTION_UNAVAILABLE");
        UUID unverified=learner();
        String unverifiedToken=token(unverified);
        db.update("UPDATE app_users SET email_confirmed=false WHERE id=?",unverified);
        expect(submit(unverifiedToken,body),401,"UNAUTHORIZED");

        expect(submit(bearer,payload(UUID.fromString("00000000-0000-1000-8000-000000000001"),f.correctOptionId(),0)),
            400,"INVALID_ATTEMPT");
        expect(submit(bearer,payload(v4(),f.correctOptionId(),-1)),400,"INVALID_ATTEMPT");
        var missing=payload(v4(),f.correctOptionId(),0);missing.remove("selectedOptionId");
        expect(submit(bearer,missing),400,"INVALID_ATTEMPT");
        expect(send(bearer,f.activityId().toString(),"{\"attemptId\":"),400,"INVALID_JSON");
        expect(send(bearer,f.activityId().toString(),"[]"),400,"INVALID_JSON");
        var invalidField=payload(v4(),f.correctOptionId(),0);invalidField.put("attemptId","not-a-uuid");
        expect(submit(bearer,invalidField),400,"INVALID_JSON");
        expect(send(bearer,"not-a-uuid",JSON.writeValueAsString(body)),400,"INVALID_JSON");
        expect(send(bearer,v4().toString(),JSON.writeValueAsString(body)),404,"ACTIVITY_UNAVAILABLE");
        var wrongRevision=payload(v4(),f.correctOptionId(),0);wrongRevision.put("activityRevisionId",v4());
        expect(submit(bearer,wrongRevision),404,"ACTIVITY_UNAVAILABLE");
        var wrongPair=payload(v4(),f.correctOptionId(),0);wrongPair.put("pairRevisionId",v4());
        expect(submit(bearer,wrongPair),404,"ACTIVITY_UNAVAILABLE");
        expect(submit(bearer,payload(v4(),v4(),0)),400,"INVALID_OPTION");

        assertEquals("UNIT_UNAVAILABLE",assertThrows(AuthProblem.class,()->
            new JdbcLearningAttemptService(db,auth,transactions,false).submit(learner,f.activityId(),
                new LearningAttemptService.Submit(v4(),f.unitRevisionId(),f.activityRevisionId(),
                    f.pairRevisionId(),f.correctOptionId(),0L))).code());
        for (UUID user:List.of(learner,editor,noProfile,reverse,unverified)) {
            assertEquals(0,attempts(user));assertEquals(0,progressRows(user));
        }
    }

    @Test void extraAttemptFieldsAreRejectedBeforeWritingOrReplaying() throws Exception {
        Fixture f=fixture();
        UUID learner=learner(),other=learner();
        String bearer=token(learner);
        var request=payload(v4(),f.correctOptionId(),0);

        var withUserId=new LinkedHashMap<>(request);
        withUserId.put("userId",other);
        var withExtra=new LinkedHashMap<>(request);
        withExtra.put("clientNote",null);
        for (var invalid:List.of(withUserId,withExtra)) {
            expect(submit(bearer,invalid),400,"INVALID_ATTEMPT");
            for (UUID user:List.of(learner,other)) {
                assertEquals(0,attempts(user));
                assertEquals(0,answers(user));
                assertEquals(0,progressRows(user));
            }
        }

        JsonNode committed=expect(submit(bearer,request),200,null);
        expect(submit(bearer,withUserId),400,"INVALID_ATTEMPT");
        expect(submit(bearer,withExtra),400,"INVALID_ATTEMPT");
        assertEquals(committed,expect(submit(bearer,request),200,null));
        assertEquals(1,attempts(learner));
        assertEquals(1,answers(learner));
        assertEquals(1,progressRows(learner));
        assertEquals(1,version(learner));
    }

    @Test void coercibleJsonTypesAreRejectedBeforeWritingOrReplaying() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        UUID attemptId=v4();
        var valid=payload(attemptId,f.correctOptionId(),0);
        List<Object> notIntegers=new ArrayList<>(List.of("0",0.9,0.0,true,"1e0"));
        notIntegers.add(null);
        for (Object bad:notIntegers) {
            var body=new LinkedHashMap<>(valid);body.put("baseVersion",bad);
            expect(submit(bearer,body),400,"INVALID_ATTEMPT");
        }
        expect(send(bearer,f.activityId().toString(),
            JSON.writeValueAsString(valid).replace("\"baseVersion\":0","\"baseVersion\":99999999999999999999")),
            400,"INVALID_ATTEMPT");
        for (String field:List.of("attemptId","unitRevisionId","activityRevisionId","pairRevisionId","selectedOptionId")) {
            for (Object bad:List.of(42,true,List.of(valid.get(field).toString()),Map.of("id",valid.get(field).toString()))) {
                var body=new LinkedHashMap<>(valid);body.put(field,bad);
                expect(submit(bearer,body),400,"INVALID_ATTEMPT");
            }
        }
        assertEquals(0,attempts(learner));assertEquals(0,answers(learner));assertEquals(0,progressRows(learner));

        JsonNode committed=expect(submit(bearer,valid),200,null);
        // A committed attemptId is not replayed for a coerced copy of its payload.
        for (Object bad:List.of("0",0.0,false)) {
            var body=new LinkedHashMap<>(valid);body.put("baseVersion",bad);
            expect(submit(bearer,body),400,"INVALID_ATTEMPT");
        }
        assertEquals(committed,expect(submit(bearer,valid),200,null));
        assertEquals(1,attempts(learner));assertEquals(1,answers(learner));assertEquals(1,version(learner));
    }

    @Test void lostAckRetryReplaysAndStaleOrReusedKeysAreRejected(CapturedOutput output) throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        JsonNode before=unitGet(bearer);
        assertEquals("not_started",before.path("progress").path("state").asText());
        assertEquals(0,before.path("progress").path("version").asLong());
        assertFalse(before.path("progress").path("persisted").asBoolean());

        UUID first=v4();
        JsonNode committed=expect(submit(bearer,payload(first,f.wrongOptionId(),0)),200,null);
        assertEquals(first.toString(),committed.path("attemptId").asText());
        assertEquals(f.unitRevisionId().toString(),committed.path("unitRevisionId").asText());
        assertEquals(f.activityRevisionId().toString(),committed.path("activityRevisionId").asText());
        assertFalse(committed.path("correct").asBoolean());
        assertEquals(f.correctOptionId().toString(),committed.path("correctOptionId").asText());
        assertFalse(committed.path("explanationEn").asText().isBlank());
        assertEquals("in_progress",committed.path("progress").path("state").asText());
        assertEquals(1,committed.path("progress").path("version").asLong());
        assertFalse(committed.has("userId"));

        // The client lost the ACK and retries the same attemptId/payload: same result, no second increment.
        assertEquals(committed,expect(submit(bearer,payload(first,f.wrongOptionId(),0)),200,null));
        assertEquals(1,attempts(learner));assertEquals(1,answers(learner));assertEquals(1,version(learner));

        expect(submit(bearer,payload(first,f.correctOptionId(),0)),409,"IDEMPOTENCY_KEY_REUSED");
        expect(submit(bearer,payload(first,f.wrongOptionId(),1)),409,"IDEMPOTENCY_KEY_REUSED");
        UUID second=v4();
        expect(submit(bearer,payload(second,f.correctOptionId(),0)),409,"STALE_PROGRESS");
        expect(submit(bearer,payload(second,f.correctOptionId(),7)),409,"STALE_PROGRESS");
        assertEquals(1,attempts(learner));assertEquals(1,version(learner));
        // Recovery after 409: the client re-reads the unit for the committed version. The learner answers
        // again; the client never resends the old answer under a new attemptId on its own.
        assertEquals(1,unitGet(bearer).path("progress").path("version").asLong());

        JsonNode next=expect(submit(bearer,payload(second,f.correctOptionId(),1)),200,null);
        assertTrue(next.path("correct").asBoolean());
        assertEquals(2,next.path("progress").path("version").asLong());
        // Replay after progress moved on still returns the original committed response.
        assertEquals(committed,expect(submit(bearer,payload(first,f.wrongOptionId(),0)),200,null));
        assertEquals(2,attempts(learner));assertEquals(2,version(learner));

        JsonNode after=unitGet(bearer);
        assertEquals("in_progress",after.path("progress").path("state").asText());
        assertEquals(2,after.path("progress").path("version").asLong());
        assertTrue(after.path("progress").path("persisted").asBoolean());
        assertFalse(after.toString().matches("(?s).*(isCorrect|correctOptionId|explanationEn|rubric|\"correct\").*"));
        assertEquals("in_progress",db.queryForObject("SELECT state FROM learning_progress WHERE user_id=?",String.class,learner));

        assertThrows(DataIntegrityViolationException.class,()->db.update(
            "UPDATE learning_attempts SET base_version=base_version WHERE user_id=?",learner));
        assertThrows(DataIntegrityViolationException.class,()->db.update("""
            DELETE FROM learning_attempt_answers WHERE attempt_row_id IN (SELECT id FROM learning_attempts WHERE user_id=?)
            """,learner));
        assertThrows(DataIntegrityViolationException.class,()->db.update("""
            INSERT INTO learning_attempts(id,user_id,attempt_id,request_hash,unit_id,activity_id,unit_revision_id,
              activity_revision_id,pair_revision_id,base_version,result_version,progress_state)
            SELECT ?,user_id,?,request_hash,unit_id,activity_id,unit_revision_id,activity_revision_id,pair_revision_id,
              base_version,result_version,progress_state FROM learning_attempts WHERE user_id=? AND attempt_id=?
            """,v4(),v4(),learner,first),"Two attempts must not commit the same progress step");
        assertEquals(0,db.queryForObject("SELECT count(*) FROM demo_attempts",Integer.class));
        assertEquals(0,db.queryForObject("SELECT count(*) FROM demo_review_events",Integer.class));

        String logs=output.getAll();
        assertFalse(logs.contains(f.wrongOptionId().toString()),"Selected option must not be logged");
        assertFalse(logs.contains(f.correctOptionId().toString()),"Answer must not be logged");
        assertFalse(logs.contains(email(learner)),"Email must not be logged");
        assertFalse(logs.contains(bearer),"Token must not be logged");
    }

    @Test void learnersCannotReadOrReplayEachOthersAttempts() throws Exception {
        Fixture f=fixture();
        UUID alice=learner(),bob=learner();
        String aliceToken=token(alice),bobToken=token(bob);
        UUID shared=v4();
        JsonNode aliceResult=expect(submit(aliceToken,payload(shared,f.correctOptionId(),0)),200,null);

        JsonNode bobView=unitGet(bobToken);
        assertEquals("not_started",bobView.path("progress").path("state").asText());
        assertFalse(bobView.path("progress").path("persisted").asBoolean());

        expect(submit(bobToken,payload(v4(),f.wrongOptionId(),0)),200,null);
        assertEquals(1,attempts(alice));assertEquals(1,attempts(bob));
        // Same attemptId and payload as Alice: Bob's key space is separate, so it is a new, stale attempt for Bob.
        expect(submit(bobToken,payload(shared,f.correctOptionId(),0)),409,"STALE_PROGRESS");
        JsonNode bobOwn=expect(submit(bobToken,payload(shared,f.correctOptionId(),1)),200,null);
        assertEquals(2,bobOwn.path("progress").path("version").asLong());

        assertEquals(aliceResult,expect(submit(aliceToken,payload(shared,f.correctOptionId(),0)),200,null));
        assertEquals(1,attempts(alice));assertEquals(1,version(alice));
        assertEquals(2,attempts(bob));assertEquals(2,version(bob));
        assertEquals(1,unitGet(aliceToken).path("progress").path("version").asLong());
        assertEquals(2,unitGet(bobToken).path("progress").path("version").asLong());
    }

    private List<Reply> concurrently(List<Map<String,Object>> bodies,String bearer,UUID lockedUser) throws Exception {
        Fixture f=fixture();
        try (var lock=dataSource.getConnection();var pool=Executors.newFixedThreadPool(bodies.size())) {
            lock.setAutoCommit(false);
            try (var statement=lock.prepareStatement(
                    "SELECT version FROM learning_progress WHERE user_id=? AND unit_id=? FOR UPDATE")) {
                statement.setObject(1,lockedUser);statement.setObject(2,f.unitId());
                try (var rows=statement.executeQuery()) { assertTrue(rows.next()); }
            }
            CountDownLatch start=new CountDownLatch(1);
            List<Future<Reply>> futures=new ArrayList<>();
            for (var body:bodies) futures.add(pool.submit(()->{start.await(10,TimeUnit.SECONDS);return submit(bearer,body);}));
            start.countDown();
            long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(15);
            // Both requests must be blocked on the same progress row before the lock is released.
            while (db.queryForObject("""
                    SELECT count(*) FROM pg_stat_activity WHERE datname=current_database() AND wait_event_type='Lock'
                    """,Integer.class)<bodies.size()) {
                assertTrue(System.nanoTime()<deadline,"Requests did not contend for the progress lock");
                Thread.sleep(20);
            }
            lock.commit();
            List<Reply> replies=new ArrayList<>();
            for (var future:futures) replies.add(future.get(15,TimeUnit.SECONDS));
            return replies;
        }
    }

    @Test void twoNewAttemptsOnTheSameVersionCannotBothCommit() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        expect(submit(bearer,payload(v4(),f.correctOptionId(),0)),200,null);
        var replies=concurrently(List.of(payload(v4(),f.correctOptionId(),1),payload(v4(),f.wrongOptionId(),1)),
            bearer,learner);
        assertEquals(Set.of(200,409),Set.of(replies.get(0).status(),replies.get(1).status()));
        Reply conflict=replies.stream().filter(reply->reply.status()==409).findFirst().orElseThrow();
        assertEquals("STALE_PROGRESS",conflict.body().path("code").asText());
        assertEquals(2,attempts(learner));assertEquals(2,version(learner));

        UUID fresh=learner();
        String freshToken=token(fresh);
        CountDownLatch start=new CountDownLatch(1);
        try (var pool=Executors.newFixedThreadPool(2)) {
            var one=pool.submit(()->{start.await(10,TimeUnit.SECONDS);return submit(freshToken,payload(v4(),f.correctOptionId(),0));});
            var two=pool.submit(()->{start.await(10,TimeUnit.SECONDS);return submit(freshToken,payload(v4(),f.wrongOptionId(),0));});
            start.countDown();
            var statuses=new HashSet<>(List.of(one.get(15,TimeUnit.SECONDS).status(),two.get(15,TimeUnit.SECONDS).status()));
            assertEquals(Set.of(200,409),statuses,"First-attempt race at version 0 must commit once");
        }
        assertEquals(1,attempts(fresh));assertEquals(1,version(fresh));
    }

    @Test void concurrentRetryOfOneAttemptIdCommitsOnce() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        expect(submit(bearer,payload(v4(),f.correctOptionId(),0)),200,null);
        UUID retried=v4();
        var replies=concurrently(List.of(payload(retried,f.wrongOptionId(),1),payload(retried,f.wrongOptionId(),1)),
            bearer,learner);
        assertEquals(200,replies.get(0).status());assertEquals(200,replies.get(1).status());
        assertEquals(replies.get(0).body(),replies.get(1).body());
        assertEquals(2,replies.get(0).body().path("progress").path("version").asLong());
        assertEquals(2,attempts(learner));assertEquals(2,version(learner));
    }

    private void awaitLockWaiters(int expected) throws InterruptedException {
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(15);
        while (db.queryForObject("""
                SELECT count(*) FROM pg_stat_activity WHERE datname=current_database() AND wait_event_type='Lock'
                """,Integer.class)<expected) {
            assertTrue(System.nanoTime()<deadline,"Expected "+expected+" sessions waiting on a lock");
            Thread.sleep(20);
        }
    }

    /**
     * Version-0 race for a learner with no progress row yet. A holder transaction inserts the same
     * placeholder row the service inserts, so both requests block on the unique key; rolling it back
     * releases them together onto a learner who still has no progress.
     */
    private List<Reply> concurrentlyFromVersionZero(List<Map<String,Object>> bodies,String bearer,UUID learner)
            throws Exception {
        Fixture f=fixture();
        try (var holder=dataSource.getConnection();var pool=Executors.newFixedThreadPool(bodies.size())) {
            holder.setAutoCommit(false);
            try (var statement=holder.prepareStatement(
                    "INSERT INTO learning_progress(user_id,unit_id,state,version) VALUES (?,?,'not_started',0)")) {
                statement.setObject(1,learner);statement.setObject(2,f.unitId());
                assertEquals(1,statement.executeUpdate());
            }
            CountDownLatch start=new CountDownLatch(1);
            List<Future<Reply>> futures=new ArrayList<>();
            for (var body:bodies) futures.add(pool.submit(()->{start.await(10,TimeUnit.SECONDS);return submit(bearer,body);}));
            start.countDown();
            awaitLockWaiters(bodies.size());
            holder.rollback();
            List<Reply> replies=new ArrayList<>();
            for (var future:futures) replies.add(future.get(15,TimeUnit.SECONDS));
            return replies;
        }
    }

    @Test void concurrentFirstAttemptRetryAtVersionZeroCommitsOnce() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        UUID attemptId=v4();
        var replies=concurrentlyFromVersionZero(
            List.of(payload(attemptId,f.correctOptionId(),0),payload(attemptId,f.correctOptionId(),0)),bearer,learner);
        JsonNode first=expect(replies.get(0),200,null),second=expect(replies.get(1),200,null);
        assertEquals(first,second,"The losing request must replay the committed response");
        assertEquals(attemptId.toString(),first.path("attemptId").asText());
        assertEquals(1,first.path("progress").path("version").asLong());
        assertEquals(1,attempts(learner));assertEquals(1,answers(learner));
        assertEquals(1,progressRows(learner));assertEquals(1,version(learner));
    }

    @Test void concurrentReuseOfOneAttemptIdWithDifferentPayloadCommitsOnce() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        UUID attemptId=v4();
        var replies=concurrentlyFromVersionZero(
            List.of(payload(attemptId,f.correctOptionId(),0),payload(attemptId,f.wrongOptionId(),0)),bearer,learner);
        assertEquals(Set.of(200,409),Set.of(replies.get(0).status(),replies.get(1).status()));
        Reply winner=replies.stream().filter(reply->reply.status()==200).findFirst().orElseThrow();
        Reply loser=replies.stream().filter(reply->reply.status()==409).findFirst().orElseThrow();
        expect(loser,409,"IDEMPOTENCY_KEY_REUSED");
        assertEquals(1,attempts(learner));assertEquals(1,answers(learner));assertEquals(1,version(learner));
        // The stored answer is the winner's, and only the winner's payload replays.
        boolean winnerCorrect=winner.body().path("correct").asBoolean();
        assertEquals(winnerCorrect,db.queryForObject("""
            SELECT a.is_correct FROM learning_attempt_answers a JOIN learning_attempts t ON t.id=a.attempt_row_id
            WHERE t.user_id=?""",Boolean.class,learner));
        UUID winnerOption=winnerCorrect?f.correctOptionId():f.wrongOptionId();
        UUID loserOption=winnerCorrect?f.wrongOptionId():f.correctOptionId();
        assertEquals(winner.body(),expect(submit(bearer,payload(attemptId,winnerOption,0)),200,null));
        expect(submit(bearer,payload(attemptId,loserOption,0)),409,"IDEMPOTENCY_KEY_REUSED");
    }

    @Test void archiveWaitingBehindAnInFlightAttemptLetsItCommitFirst() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        expect(submit(bearer,payload(v4(),f.correctOptionId(),0)),200,null);
        try (var lock=dataSource.getConnection();var pool=Executors.newFixedThreadPool(2)) {
            lock.setAutoCommit(false);
            try (var statement=lock.prepareStatement(
                    "SELECT version FROM learning_progress WHERE user_id=? AND unit_id=? FOR UPDATE")) {
                statement.setObject(1,learner);statement.setObject(2,f.unitId());
                try (var rows=statement.executeQuery()) { assertTrue(rows.next()); }
            }
            // The attempt reads its snapshot (FOR SHARE on the unit) and then waits on the progress lock.
            var attempt=pool.submit(()->submit(bearer,payload(v4(),f.wrongOptionId(),1)));
            awaitLockWaiters(1);
            // Archiving now has to wait for the attempt's share lock on the unit row.
            var archive=pool.submit(()->db.update("UPDATE learning_units SET archived_at=now() WHERE id=?",f.unitId()));
            awaitLockWaiters(2);
            lock.commit();
            JsonNode committed=expect(attempt.get(15,TimeUnit.SECONDS),200,null);
            assertEquals(1,archive.get(15,TimeUnit.SECONDS));
            assertEquals(2,committed.path("progress").path("version").asLong());
            assertEquals(2,attempts(learner));assertEquals(2,answers(learner));assertEquals(2,version(learner));
            // After the archive commits, new attempts are retired and write nothing.
            expect(submit(bearer,payload(v4(),f.correctOptionId(),2)),410,"CONTENT_RETIRED");
            assertEquals(2,attempts(learner));assertEquals(2,version(learner));
        } finally {
            db.update("UPDATE learning_units SET archived_at=NULL WHERE id=?",f.unitId());
        }
    }

    @Test void attemptWaitingBehindAnInFlightArchiveIsRetiredWithoutWriting() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        expect(submit(bearer,payload(v4(),f.correctOptionId(),0)),200,null);
        try (var archive=dataSource.getConnection();var pool=Executors.newFixedThreadPool(1)) {
            archive.setAutoCommit(false);
            try (var statement=archive.prepareStatement("UPDATE learning_units SET archived_at=now() WHERE id=?")) {
                statement.setObject(1,f.unitId());
                assertEquals(1,statement.executeUpdate());
            }
            // The attempt's snapshot (FOR SHARE on the unit) waits for the uncommitted archive.
            var attempt=pool.submit(()->submit(bearer,payload(v4(),f.wrongOptionId(),1)));
            awaitLockWaiters(1);
            archive.commit();
            expect(attempt.get(15,TimeUnit.SECONDS),410,"CONTENT_RETIRED");
            assertEquals(1,attempts(learner));assertEquals(1,answers(learner));assertEquals(1,version(learner));
        } finally {
            db.update("UPDATE learning_units SET archived_at=NULL WHERE id=?",f.unitId());
        }
    }

    @Test void retiredContentRejectsNewAttemptsButReplaysCommittedOnes() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        UUID committedId=v4();
        JsonNode committed=expect(submit(bearer,payload(committedId,f.correctOptionId(),0)),200,null);
        db.update("UPDATE learning_units SET archived_at=now() WHERE id=?",f.unitId());
        try {
            expect(submit(bearer,payload(v4(),f.correctOptionId(),1)),410,"CONTENT_RETIRED");
            assertEquals(committed,expect(submit(bearer,payload(committedId,f.correctOptionId(),0)),200,null));
            expect(submit(bearer,payload(committedId,f.wrongOptionId(),0)),409,"IDEMPOTENCY_KEY_REUSED");
        } finally { db.update("UPDATE learning_units SET archived_at=NULL WHERE id=?",f.unitId()); }
        db.update("UPDATE learning_pairs SET archived_at=now() WHERE id=?",f.pairId());
        try { expect(submit(bearer,payload(v4(),f.correctOptionId(),1)),410,"CONTENT_RETIRED"); }
        finally { db.update("UPDATE learning_pairs SET archived_at=NULL WHERE id=?",f.pairId()); }
        assertEquals(1,attempts(learner));assertEquals(1,answers(learner));assertEquals(1,version(learner));

        // A fresh learner on retired content: 410 and not even a progress row.
        UUID fresh=learner();
        db.update("UPDATE learning_units SET archived_at=now() WHERE id=?",f.unitId());
        try { expect(submit(token(fresh),payload(v4(),f.correctOptionId(),0)),410,"CONTENT_RETIRED"); }
        finally { db.update("UPDATE learning_units SET archived_at=NULL WHERE id=?",f.unitId()); }
        assertEquals(0,attempts(fresh));assertEquals(0,progressRows(fresh));
    }

    record RevisionTwo(UUID unitRevisionId,UUID activityRevisionId,UUID correctOptionId,UUID wrongOptionId) {}

    /**
     * Test-only revision 2 of the same unit and logical activity. The CMS cannot create a second revision
     * yet, so the rows move draft → in_review → approved → published through the same V7/V8 DB guards.
     */
    private RevisionTwo publishRevisionTwo(Fixture f) {
        UUID editor=actor("editor"),publisher=actor("publisher");
        UUID unitRevision=v4(),activityRevision=v4(),correct=v4(),wrong=v4();
        db.update("""
            INSERT INTO learning_unit_revisions(id,unit_id,revision_no,title_en,objective_en,created_by)
            VALUES (?,?,2,'Self-introduction','Introduce yourself in Japanese (revision 2)',?)""",
            unitRevision,f.unitId(),editor);
        db.update("""
            INSERT INTO learning_activity_revisions(id,unit_revision_id,activity_id,pair_revision_id,activity_type,
              prompt_en,explanation_en,created_by)
            VALUES (?,?,?,?,'single_choice','Choose the polite Japanese sentence for: I am a student.',
              'は marks the topic; です makes the statement polite.',?)""",
            activityRevision,unitRevision,f.activityId(),f.pairRevisionId(),editor);
        db.update("""
            INSERT INTO learning_activity_options(id,activity_revision_id,display_order,option_text,is_correct)
            VALUES (?,?,0,'私は学生です。',true),(?,?,1,'私は医者です。',false)""",
            correct,activityRevision,wrong,activityRevision);
        for (String key:List.of("title","objective","prompt","explanation","option:"+correct,"option:"+wrong))
            db.update("""
                INSERT INTO learning_component_provenance(id,unit_revision_id,component_key,author_name,source_kind,
                  reference_note,rights_basis,license_code,attribution)
                VALUES (?,?,?,'JaLish fixture author','original','self-authored fixture; no external source',
                  'author-owned test fixture','fixture-only','JaLish test fixture')""",v4(),unitRevision,key);
        db.update("UPDATE learning_unit_revisions SET status='in_review',version=version+1 WHERE id=?",unitRevision);
        db.update("UPDATE learning_activity_revisions SET status='in_review',version=version+1 WHERE id=?",activityRevision);
        db.update("UPDATE learning_activity_revisions SET status='approved',reviewed_by=?,version=version+1 WHERE id=?",
            publisher,activityRevision);
        db.update("""
            UPDATE learning_unit_revisions SET status='approved',reviewed_by=?,rights_confirmed=true,version=version+1
            WHERE id=?""",publisher,unitRevision);
        db.update("UPDATE learning_activity_revisions SET status='published',published_at=now(),version=version+1 WHERE id=?",
            activityRevision);
        db.update("UPDATE learning_unit_revisions SET status='published',published_at=now(),version=version+1 WHERE id=?",
            unitRevision);
        db.update("UPDATE learning_units SET current_revision_id=? WHERE id=?",unitRevision,f.unitId());
        return new RevisionTwo(unitRevision,activityRevision,correct,wrong);
    }

    @Test void supersededRevisionRejectsNewAttemptsButReplaysCommittedOnes() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        UUID committedId=v4();
        JsonNode committed=expect(submit(bearer,payload(committedId,f.wrongOptionId(),0)),200,null);
        RevisionTwo next=publishRevisionTwo(f);
        try {
            // Superseded: revision 1 is still published and immutable, but no longer current → 410, no write.
            expect(submit(bearer,payload(v4(),f.correctOptionId(),1)),410,"CONTENT_RETIRED");
            assertEquals(1,attempts(learner));assertEquals(1,version(learner));
            // The committed attempt keeps its revision-1 snapshot and replays unchanged.
            assertEquals(committed,expect(submit(bearer,payload(committedId,f.wrongOptionId(),0)),200,null));
            // Mismatched IDs (revision-1 unit with revision-2 activity) are not a retirement: 404.
            var mixed=payload(v4(),next.correctOptionId(),1);mixed.put("activityRevisionId",next.activityRevisionId());
            expect(submit(bearer,mixed),404,"ACTIVITY_UNAVAILABLE");

            JsonNode reloaded=unitGet(bearer);
            assertEquals(next.unitRevisionId().toString(),reloaded.path("unitRevisionId").asText());
            assertEquals(f.activityId().toString(),reloaded.path("activity").path("activityId").asText());
            assertEquals(next.activityRevisionId().toString(),reloaded.path("activity").path("activityRevisionId").asText());
            assertEquals(1,reloaded.path("progress").path("version").asLong());

            var current=payload(v4(),f.correctOptionId(),1);
            current.put("unitRevisionId",next.unitRevisionId());current.put("activityRevisionId",next.activityRevisionId());
            expect(submit(bearer,current),400,"INVALID_OPTION");
            current.put("selectedOptionId",next.correctOptionId());
            JsonNode graded=expect(submit(bearer,current),200,null);
            assertTrue(graded.path("correct").asBoolean());
            assertEquals(next.unitRevisionId().toString(),graded.path("unitRevisionId").asText());
            assertEquals(2,graded.path("progress").path("version").asLong());
            assertEquals(List.of(f.unitRevisionId(),next.unitRevisionId()),db.queryForList(
                "SELECT unit_revision_id FROM learning_attempts WHERE user_id=? ORDER BY result_version",UUID.class,learner));
        } finally {
            db.update("UPDATE learning_units SET current_revision_id=? WHERE id=?",f.unitRevisionId(),f.unitId());
        }
    }

    @Test void commitFailureReturns503AndLeavesNoAttempt() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        // A deferred constraint trigger runs only at COMMIT, after every statement in the service succeeded.
        db.execute("CREATE FUNCTION fail_attempt_at_commit() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN "
            +"IF NEW.user_id='"+learner+"' THEN RAISE EXCEPTION 'injected commit failure'; END IF; RETURN NULL; END $$");
        db.execute("CREATE CONSTRAINT TRIGGER fail_attempt_commit AFTER INSERT ON learning_attempts "
            +"DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION fail_attempt_at_commit()");
        UUID attemptId=v4();
        try {
            var service=new JdbcLearningAttemptService(db,auth,transactions,true);
            var failure=assertThrows(app.jalish.application.LearningDependencyUnavailable.class,()->service.submit(
                learner,f.activityId(),new LearningAttemptService.Submit(attemptId,f.unitRevisionId(),
                    f.activityRevisionId(),f.pairRevisionId(),f.correctOptionId(),0L)));
            assertInstanceOf(org.springframework.transaction.TransactionException.class,failure.getCause(),
                "The failure must come from COMMIT, not from a statement");
            expect(submit(bearer,payload(attemptId,f.correctOptionId(),0)),503,"DEPENDENCY_UNAVAILABLE");
        } finally {
            db.execute("DROP TRIGGER fail_attempt_commit ON learning_attempts");
            db.execute("DROP FUNCTION fail_attempt_at_commit()");
        }
        assertEquals(0,attempts(learner));assertEquals(0,answers(learner));assertEquals(0,progressRows(learner));
        JsonNode retried=expect(submit(bearer,payload(attemptId,f.correctOptionId(),0)),200,null);
        assertEquals(1,retried.path("progress").path("version").asLong());
        assertEquals(1,attempts(learner));assertEquals(1,version(learner));
    }

    @Test void failureBetweenWritesRollsBackAttemptAnswerAndProgress() throws Exception {
        Fixture f=fixture();
        UUID learner=learner();
        String bearer=token(learner);
        db.execute("CREATE FUNCTION fail_learning_progress_update() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN "
            +"IF NEW.user_id='"+learner+"' THEN RAISE EXCEPTION 'injected progress failure'; END IF; RETURN NEW; END $$");
        db.execute("CREATE TRIGGER fail_learning_progress BEFORE UPDATE ON learning_progress FOR EACH ROW "
            +"EXECUTE FUNCTION fail_learning_progress_update()");
        UUID attemptId=v4();
        try {
            expect(submit(bearer,payload(attemptId,f.correctOptionId(),0)),503,"DEPENDENCY_UNAVAILABLE");
        } finally {
            db.execute("DROP TRIGGER fail_learning_progress ON learning_progress");
            db.execute("DROP FUNCTION fail_learning_progress_update()");
        }
        assertEquals(0,attempts(learner));assertEquals(0,answers(learner));assertEquals(0,progressRows(learner));
        assertFalse(unitGet(bearer).path("progress").path("persisted").asBoolean());
        // The client did not get an ACK; retrying the same attemptId now commits exactly once.
        JsonNode retried=expect(submit(bearer,payload(attemptId,f.correctOptionId(),0)),200,null);
        assertEquals(1,retried.path("progress").path("version").asLong());
        assertEquals(1,attempts(learner));assertEquals(1,version(learner));
    }

    @Test void openApiDescribesAttemptContractWithoutUserId() throws Exception {
        var openapi=JSON.readTree(mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString());
        JsonNode operation=openapi.path("paths").path("/api/v1/learning/activities/{activityId}/attempts").path("post");
        assertFalse(operation.isMissingNode());
        for (String status:List.of("200","400","401","403","404","409","410","503"))
            assertTrue(operation.path("responses").has(status),"Missing response "+status);
        JsonNode schemas=openapi.path("components").path("schemas");
        String requestRef=operation.path("requestBody").path("content").path("application/json").path("schema").path("$ref").asText();
        JsonNode request=schemas.path(requestRef.substring(requestRef.lastIndexOf('/')+1));
        Set<String> fields=new HashSet<>();
        request.path("properties").fieldNames().forEachRemaining(fields::add);
        assertEquals(Set.of("attemptId","unitRevisionId","activityRevisionId","pairRevisionId","selectedOptionId","baseVersion"),fields);
        assertEquals(JSON.getNodeFactory().booleanNode(false),request.path("additionalProperties"));
        Set<String> required=new HashSet<>();
        request.path("required").forEach(field->required.add(field.asText()));
        assertEquals(fields,required);
        String resultRef=operation.path("responses").path("200").path("content").path("application/json").path("schema").path("$ref").asText();
        JsonNode result=schemas.path(resultRef.substring(resultRef.lastIndexOf('/')+1));
        for (String field:List.of("attemptId","unitRevisionId","activityRevisionId","correct","correctOptionId","explanationEn","progress"))
            assertTrue(result.path("properties").has(field),"Missing result field "+field);
        assertFalse(result.path("properties").has("userId"));
    }
}
