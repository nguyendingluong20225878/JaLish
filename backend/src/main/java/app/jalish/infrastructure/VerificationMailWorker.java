package app.jalish.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name="jalish.auth.mail-worker",havingValue="true")
public class VerificationMailWorker {
    private static final Logger log = LoggerFactory.getLogger(VerificationMailWorker.class);
    private final JdbcTemplate db;
    private final ObjectMapper json;
    private final AuthCryptography crypto;
    private final JavaMailSender mail;
    private final String origin;
    private final String from;
    public VerificationMailWorker(JdbcTemplate db,ObjectMapper json,AuthCryptography crypto,JavaMailSender mail,
                                  @Value("${jalish.auth.public-origin:http://localhost:5173}") String origin,
                                  @Value("${jalish.auth.mail-from:no-reply@jalish.invalid}") String from) {
        this.db=db;this.json=json;this.crypto=crypto;this.mail=mail;this.origin=origin;this.from=from;
    }
    @Scheduled(fixedDelayString="${jalish.auth.mail-poll-ms:3000}")
    @Transactional
    public void dispatch() {
        var rows=db.query("SELECT id,payload::text,attempts FROM outbox_messages WHERE type='verify_email' AND processed_at IS NULL AND attempts<5 AND available_at<=now() ORDER BY available_at FOR UPDATE SKIP LOCKED LIMIT 10",
                (rs,n)->new Pending(UUID.fromString(rs.getString(1)),rs.getString(2),rs.getInt(3)));
        for (Pending row:rows) {
            try {
                JsonNode payload=json.readTree(row.payload());
                UUID user=UUID.fromString(payload.path("userId").asText());
                UUID tokenId=UUID.fromString(payload.path("tokenId").asText());
                Boolean live=db.queryForObject("SELECT EXISTS(SELECT 1 FROM account_tokens WHERE id=? AND consumed_at IS NULL AND expires_at>now())",Boolean.class,tokenId);
                if (!Boolean.TRUE.equals(live)) {
                    db.update("UPDATE outbox_messages SET payload=jsonb_build_object('tokenId',payload->>'tokenId','userId',payload->>'userId','keyId',payload->>'keyId'),processed_at=now() WHERE id=?",row.id());
                    log.info("verification_mail_skipped messageId={}", row.id());
                    continue;
                }
                String email=db.queryForObject("SELECT normalized_email FROM app_users WHERE id=?",String.class,user);
                if (!crypto.keyId().equals(payload.path("keyId").asText())) throw new IllegalStateException("Outbox key unavailable");
                String token=crypto.decrypt(new AuthCryptography.Encrypted(payload.path("nonce").asText(),payload.path("ciphertext").asText()),row.id().toString());
                SimpleMailMessage message=new SimpleMailMessage();
                message.setFrom(from);message.setTo(email);message.setSubject("Verify your JaLish email");
                message.setText("Open this link to verify your email: "+origin+"/verify#token="+token);
                mail.send(message);
                db.update("UPDATE outbox_messages SET payload=jsonb_build_object('tokenId',payload->>'tokenId','userId',payload->>'userId','keyId',payload->>'keyId'),processed_at=now(),attempts=attempts+1 WHERE id=?",row.id());
                log.info("verification_mail_sent messageId={}", row.id());
            } catch (Exception ex) {
                int attempt = row.attempts() + 1;
                db.update("UPDATE outbox_messages SET attempts=attempts+1,available_at=now()+make_interval(secs => ?) WHERE id=?",
                        Math.min(300,5*attempt),row.id());
                logFailure(row.id(), attempt, ex);
            }
        }
    }
    static void logFailure(UUID messageId, int attempt, Exception failure) {
        String cause = failure.getClass().getSimpleName();
        if (attempt >= 5) log.error("verification_mail_exhausted messageId={} attempt={} cause={}", messageId, attempt, cause);
        else log.warn("verification_mail_retry messageId={} attempt={} cause={}", messageId, attempt, cause);
    }
    private record Pending(UUID id,String payload,int attempts) {}
}
