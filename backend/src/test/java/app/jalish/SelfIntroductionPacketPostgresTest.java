package app.jalish;

import app.jalish.application.AuthService;
import app.jalish.application.ContentService;
import app.jalish.application.LearningContentService;
import app.jalish.application.LearningContentService.AuthoredText;
import app.jalish.application.LearningContentService.Create;
import app.jalish.application.LearningContentService.OptionInput;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Dry run of the N5 self-introduction packet (workstream 011) through the real CMS guards, learner GET and
 * attempt POST on PostgreSQL. Values are read from the committed packet, so the test follows the packet.
 * Publication happens only in this test's own throwaway database with test-only editor/publisher accounts;
 * it is not Publisher evidence (ADR 0008) and never reaches a real catalog or real learners.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SelfIntroductionPacketPostgresTest {
    private static final Path PACKET=Path.of("..","workstreams","011-e3-self-introduction",
        "self-introduction-n5-r1-packet.md");
    private static final ObjectMapper JSON=new ObjectMapper();
    private static EmbeddedPostgres embedded;
    private static String createdDatabase;

    private static String dbUser() {
        return System.getenv().getOrDefault("JALISH_TEST_DB_USER",System.getenv("JALISH_TEST_DB_URL")!=null?"jalish":"postgres");
    }
    private static String dbPassword() {
        return System.getenv().getOrDefault("JALISH_TEST_DB_PASSWORD",
            System.getenv("JALISH_TEST_DB_URL")!=null?"local_demo_only":"postgres");
    }
    /** Publishes the single self-introduction unit, so it needs its own database like the attempt test. */
    private static synchronized String testUrl() {
        String supplied=System.getenv("JALISH_TEST_DB_URL");
        try {
            if (supplied!=null && !supplied.isBlank()) {
                if (createdDatabase==null) {
                    String name="jalish_packet_"+UUID.randomUUID().toString().replace("-","");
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
        props.add("spring.datasource.url",SelfIntroductionPacketPostgresTest::testUrl);
        props.add("spring.datasource.username",SelfIntroductionPacketPostgresTest::dbUser);
        props.add("spring.datasource.password",SelfIntroductionPacketPostgresTest::dbPassword);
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
    @Autowired PasswordEncoder passwords;

    /** Packet values, read from markdown tables so a packet edit cannot silently diverge from this run. */
    record Packet(List<String> lines) {
        static Packet load() throws Exception { return new Packet(Files.readAllLines(PACKET,StandardCharsets.UTF_8)); }
        /** Lines of one numbered section ("## 3."), so later change logs cannot shadow the live tables. */
        Packet section(String number) {
            int start=-1,end=lines.size();
            for (int i=0;i<lines.size();i++) {
                if (lines.get(i).startsWith("## "+number+" ")) start=i;
                else if (start>=0 && lines.get(i).startsWith("## ")) { end=i;break; }
            }
            assertTrue(start>=0,"Missing packet section "+number);
            return new Packet(lines.subList(start,end));
        }
        /** Last cell of the single table row whose first cell is {@code key}. */
        String row(String key) { return cells(key).getLast(); }
        List<String> cells(String key) {
            var rows=lines.stream().filter(l->l.startsWith("| "+key+" |")).toList();
            assertEquals(1,rows.size(),()->"Expected one packet row for "+key);
            String r=rows.getFirst();
            return List.of(r.substring(2,r.length()-2).split(" \\| ",-1));
        }
        /** Code-quoted value: text inside the first pair of backticks; otherwise the whole cell. */
        static String code(String cell) {
            int start=cell.indexOf('`');
            return start==0?cell.substring(1,cell.indexOf('`',1)):cell;
        }
        String quote(String prefix) {
            var rows=lines.stream().filter(l->l.startsWith("> "+prefix)).toList();
            assertEquals(1,rows.size(),()->"Expected one packet quote starting "+prefix);
            return rows.getFirst().substring(2);
        }
    }

    private UUID actor(String... roles) {
        UUID user=UUID.randomUUID();
        db.update("INSERT INTO app_users(id,normalized_email,password_hash,email_confirmed) VALUES (?,?,?,true)",
            user,email(user),passwords.encode("fixture-password-only"));
        for (String role:roles) db.update("INSERT INTO user_roles(user_id,role) VALUES (?,?)",user,role);
        return user;
    }
    private static String email(UUID user) { return "packet-dry-run-"+user+"@example.invalid"; }
    private String learnerToken() {
        UUID user=actor("learner");
        db.update("INSERT INTO user_profiles(user_id) VALUES (?)",user);
        auth.updateMe(user,new AuthService.ProfileUpdate("en","ja",null,null,"Asia/Tokyo",15,0));
        return auth.login(email(user),"fixture-password-only","fixture-"+user).accessToken();
    }

    @Test void packetPassesCmsGuardsAndLearnerFlow() throws Exception {
        Packet all=Packet.load(),learner=all.section("1."),p=all.section("3."),prov=all.section("4.");
        String author=Packet.code(p.row("`sourceAuthor`"));
        var titleRow=prov.cells("`title`");
        String attribution=Packet.code(titleRow.get(4)),license=Packet.code(titleRow.get(5));
        String rightsBasis=prov.quote("Content owner "+author+" confirmed");
        assertEquals("nguyendingluong20225878",author);
        assertEquals("JaLish",attribution);
        assertEquals("JALISH-ORIGINAL",license);
        assertEquals(license,Packet.code(p.row("`licenseCode`")));
        assertTrue(Packet.code(p.row("`sourceVersion`")).startsWith("packet-blob:"));

        // Pair: draft -> in_review -> approved -> published with test-only accounts.
        UUID editor=actor("editor"),publisher=actor("publisher");
        var pairInput=new ContentService.Create(Packet.code(p.row("`englishLemma`")),Packet.code(p.row("`japaneseLemma`")),
            Packet.code(p.row("`partOfSpeech`")),p.row("`englishDefinition`"),p.row("`japaneseSenseDefinition`"),
            p.row("`displayEnglish`"),p.row("`displayJapanese`"),p.row("`japaneseReading`"),p.row("`usageNoteEnglish`"),
            p.row("`contextEnglish`"),p.row("`contextJapanese`"),p.row("`exampleEnglish`"),p.row("`exampleJapanese`"),
            Packet.code(p.row("`sourceKind`")),null,author,Packet.code(p.row("`sourceVersion`")),license);
        assertEquals("I'm [name]",pairInput.englishLemma());
        assertEquals("expression",pairInput.partOfSpeech());
        assertEquals("original",pairInput.sourceKind());
        var pair=pairs.create(editor,pairInput);
        var pairReview=pairs.submit(editor,pair.revisionId(),pair.version());
        var pairApproved=pairs.approve(publisher,pair.revisionId(),pairReview.version(),true);
        pairs.publish(publisher,pair.revisionId(),pairApproved.version());

        var pairResponse=mvc.perform(get("/api/v1/pairs/"+pair.pairId())).andReturn().getResponse();
        String pairBody=pairResponse.getContentAsString(StandardCharsets.UTF_8);
        assertEquals(200,pairResponse.getStatus(),pairBody);
        assertTrue(pairBody.contains(pairInput.displayJapanese()) && pairBody.contains(pairInput.contextJapanese()));
        assertFalse(pairBody.contains("[name]"),"Internal lemma label must not reach the public pair");

        // Unit: every component carries the packet provenance; options keep packet order A, B, C.
        Map<String,String> notes=new LinkedHashMap<>();
        for (String key:List.of("`title`","`objective`","`prompt`","`explanation`")) notes.put(key,prov.cells(key).get(2));
        var optionRows=prov.lines().stream().filter(l->l.startsWith("| `option:` ")).toList();
        assertEquals(3,optionRows.size());
        List<String> optionText=List.of(learner.row("option thứ tự 0 (A)"),learner.row("option thứ tự 1 (B, đúng)"),
            learner.row("option thứ tự 2 (C)"));
        String explanation=learner.quote("“"+optionText.get(1)+"”");
        java.util.function.BiFunction<String,String,AuthoredText> text=(value,note)->
            new AuthoredText(value,author,"original",note,rightsBasis,license,attribution);
        var options=new java.util.ArrayList<OptionInput>();
        for (int i=0;i<3;i++) {
            String row=optionRows.get(i);
            assertTrue(row.contains("`"+optionText.get(i)+"`"),"Provenance row order must match option order");
            options.add(new OptionInput(text.apply(optionText.get(i),row.substring(2).split(" \\| ")[2]),i==1));
        }
        var draft=learning.create(editor,new Create(text.apply(learner.row("`titleEn`"),notes.get("`title`")),
            text.apply(learner.row("`objectiveEn`"),notes.get("`objective`")),
            text.apply(learner.row("`promptEn`"),notes.get("`prompt`")),
            text.apply(explanation,notes.get("`explanation`")),pair.revisionId(),options));
        var submitted=learning.submit(editor,draft.unitRevisionId(),draft.version());
        var approved=learning.approve(publisher,draft.unitRevisionId(),submitted.version(),true);
        learning.publish(publisher,draft.unitRevisionId(),approved.version());

        var review=learning.review(editor,draft.unitRevisionId());
        assertEquals(7,review.provenance().size());
        for (var row:review.provenance()) {
            assertEquals(author,row.authorName());assertEquals("original",row.sourceKind());
            assertEquals(rightsBasis,row.rightsBasis());assertEquals(license,row.licenseCode());
            assertEquals(attribution,row.attribution());
            assertTrue(row.referenceNote().contains("No ")&&row.referenceNote().contains("imported."));
        }
        assertEquals(optionText,review.options().stream().map(LearningContentService.ReviewOption::text).toList());
        UUID[] optionIds=review.options().stream().map(LearningContentService.ReviewOption::id).toArray(UUID[]::new);

        // Learner GET: packet copy, uniform attribution, nothing that gives away or explains the answer.
        String bearer=learnerToken();
        var unitResponse=mvc.perform(get("/api/v1/learning/units/self-introduction")
            .header("Authorization","Bearer "+bearer)).andReturn().getResponse();
        assertEquals(200,unitResponse.getStatus());
        String unitRaw=unitResponse.getContentAsString(StandardCharsets.UTF_8);
        JsonNode unit=JSON.readTree(unitRaw);
        assertEquals(learner.row("`titleEn`"),unit.path("titleEn").asText());
        assertEquals(learner.row("`objectiveEn`"),unit.path("objectiveEn").asText());
        assertEquals(learner.row("`promptEn`"),unit.path("activity").path("prompt").asText());
        var shown=new java.util.ArrayList<String>();
        unit.path("activity").path("options").forEach(o->shown.add(o.path("text").asText()));
        assertEquals(optionText,shown);
        unit.path("activity").path("attribution").forEach(a->assertEquals(attribution,a.path("text").asText()));
        var keys=new java.util.ArrayList<String>();
        unit.path("activity").path("attribution").forEach(a->keys.add(a.path("componentKey").asText()));
        assertEquals(6,keys.size(),"title, objective, prompt and three options; explanation stays hidden until ACK");
        assertFalse(keys.contains("explanation"));
        for (String hidden:List.of("explanation","correct","isCorrect",author,rightsBasis,license,notes.get("`prompt`")))
            assertFalse(unitRaw.contains(hidden),"Learner GET leaks "+hidden);

        // Attempts A, B, C: only B is correct, and every ACK carries the packet explanation verbatim.
        String activityId=unit.path("activity").path("activityId").asText();
        long version=0;
        for (int i=0;i<3;i++) {
            var body=new LinkedHashMap<String,Object>();
            body.put("attemptId",UUID.randomUUID());body.put("unitRevisionId",draft.unitRevisionId());
            body.put("activityRevisionId",draft.activityRevisionId());body.put("pairRevisionId",pair.revisionId());
            body.put("selectedOptionId",optionIds[i]);body.put("baseVersion",version);
            var response=mvc.perform(post("/api/v1/learning/activities/"+activityId+"/attempts")
                .cookie(new Cookie("XSRF-TOKEN","fixture-csrf")).header("X-XSRF-TOKEN","fixture-csrf")
                .header("Authorization","Bearer "+bearer).contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body))).andReturn().getResponse();
            String ackRaw=response.getContentAsString(StandardCharsets.UTF_8);
            assertEquals(200,response.getStatus(),ackRaw);
            JsonNode ack=JSON.readTree(ackRaw);
            assertEquals(i==1,ack.path("correct").asBoolean(),"Option "+i);
            assertEquals(optionIds[1].toString(),ack.path("correctOptionId").asText());
            assertEquals(explanation,ack.path("explanationEn").asText());
            version=ack.path("progress").path("version").asLong();
        }
        assertEquals(3,version);
    }
}
