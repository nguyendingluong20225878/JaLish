package app.jalish.infrastructure;

import app.jalish.application.AuthProblem;
import app.jalish.application.AuthService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JdbcAuthService implements AuthService {
    private final JdbcTemplate db;
    private final PasswordEncoder passwords;
    private final AuthCryptography crypto;
    private final JwtEncoder jwt;
    private final ObjectMapper json;
    private final AuthRateLimiter limiter;
    private final String issuer;
    private final String kid;
    private final String dummyHash;
    public JdbcAuthService(JdbcTemplate db, PasswordEncoder passwords, AuthCryptography crypto, JwtEncoder jwt, AuthRateLimiter limiter,
                       ObjectMapper json,@Value("${jalish.auth.issuer:jalish-local}") String issuer,
                       @Value("${jalish.auth.key-id:local-rsa-v1}") String kid) {
        this.db=db; this.passwords=passwords; this.crypto=crypto; this.jwt=jwt; this.json=json; this.limiter=limiter;
        this.issuer=issuer; this.kid=kid; this.dummyHash=passwords.encode("not-a-real-user-password");
    }
    private String email(String input) {
        if (input==null) throw new AuthProblem(400,"INVALID_EMAIL");
        String value=input.strip().toLowerCase(java.util.Locale.ROOT);
        if (value.length()>320 || !value.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new AuthProblem(400,"INVALID_EMAIL");
        return value;
    }
    private void password(String value) {
        if (value==null || value.length()<12 || value.length()>128) throw new AuthProblem(400,"INVALID_PASSWORD");
    }
    private void rate(String action,String subject,int max) {
        if (limiter.hit(action,subject)>max) throw new AuthProblem(429,"RATE_LIMITED");
    }
    @Transactional
    public void register(String rawEmail,String rawPassword,String ip) {
        String email=email(rawEmail); password(rawPassword); rate("register-ip",ip,10); rate("register-email",email,3);
        UUID user=UUID.randomUUID();
        int inserted=db.update("INSERT INTO app_users(id,normalized_email,password_hash) VALUES (?,?,?) ON CONFLICT(normalized_email) DO NOTHING",
                user,email,passwords.encode(rawPassword));
        if (inserted==0) return;
        db.update("INSERT INTO user_roles(user_id,role) VALUES (?,'learner')",user);
        db.update("INSERT INTO user_profiles(user_id) VALUES (?)",user);
        issueEmailToken(user,"verify_email",Duration.ofHours(24));
    }
    @Transactional
    public void resend(String rawEmail,String ip) {
        String email=email(rawEmail); rate("resend-ip",ip,10); rate("resend-email",email,3);
        List<UUID> users=db.queryForList("SELECT id FROM app_users WHERE normalized_email=? AND email_confirmed=false",UUID.class,email);
        if (users.isEmpty()) return;
        UUID user=users.getFirst();
        db.update("UPDATE account_tokens SET consumed_at=now() WHERE user_id=? AND purpose='verify_email' AND consumed_at IS NULL",user);
        issueEmailToken(user,"verify_email",Duration.ofHours(24));
    }
    private void issueEmailToken(UUID user,String purpose,Duration ttl) {
        UUID tokenId=UUID.randomUUID(); String token=crypto.token(); UUID messageId=UUID.randomUUID();
        db.update("INSERT INTO account_tokens(id,user_id,purpose,token_hash,issued_at,expires_at) VALUES (?,?,?,?,now(),now()+make_interval(secs => ?))",
                tokenId,user,purpose,crypto.hash(token),ttl.toSeconds());
        var encrypted=crypto.encrypt(token,messageId.toString());
        try {
            String payload=json.writeValueAsString(Map.of("tokenId",tokenId.toString(),"userId",user.toString(),
                    "keyId",crypto.keyId(),"nonce",encrypted.nonce(),"ciphertext",encrypted.ciphertext()));
            db.update("INSERT INTO outbox_messages(id,type,payload) VALUES (?,'verify_email',?::jsonb)",messageId,payload);
        } catch (JsonProcessingException ex) { throw new IllegalStateException(ex); }
    }
    @Transactional
    public void verify(String token) {
        if (token==null || !token.matches("[A-Za-z0-9_-]{43}")) throw new AuthProblem(400,"INVALID_TOKEN");
        var rows=db.query("SELECT id,user_id,expires_at,consumed_at FROM account_tokens WHERE token_hash=? AND purpose='verify_email' FOR UPDATE",
                (rs,n)->new AccountToken(UUID.fromString(rs.getString(1)),UUID.fromString(rs.getString(2)),
                        rs.getTimestamp(3).toInstant(),rs.getTimestamp(4)==null?null:rs.getTimestamp(4).toInstant()),crypto.hash(token));
        if (rows.isEmpty()) throw new AuthProblem(400,"INVALID_TOKEN");
        AccountToken row=rows.getFirst();
        if (row.consumedAt()!=null) {
            Boolean confirmed=db.queryForObject("SELECT email_confirmed FROM app_users WHERE id=?",Boolean.class,row.userId());
            if (Boolean.TRUE.equals(confirmed)) return;
            throw new AuthProblem(400,"INVALID_TOKEN");
        }
        if (!row.expiresAt().isAfter(Instant.now())) throw new AuthProblem(410,"TOKEN_EXPIRED");
        db.update("UPDATE account_tokens SET consumed_at=now() WHERE id=?",row.id());
        db.update("UPDATE app_users SET email_confirmed=true WHERE id=?",row.userId());
    }
    @Transactional
    public Session login(String rawEmail,String rawPassword,String ip) {
        String email=email(rawEmail); rate("login-ip",ip,20); rate("login-email",email,5);
        var users=db.query("SELECT id,password_hash,email_confirmed,disabled_at IS NOT NULL FROM app_users WHERE normalized_email=?",
                (rs,n)->new LoginUser(UUID.fromString(rs.getString(1)),rs.getString(2),rs.getBoolean(3),rs.getBoolean(4)),email);
        LoginUser user=users.isEmpty()?null:users.getFirst();
        boolean matched=passwords.matches(rawPassword==null?"":rawPassword,user==null?dummyHash:user.passwordHash());
        if (user==null || !matched || user.disabled()) throw new AuthProblem(401,"INVALID_CREDENTIALS");
        if (!user.confirmed()) throw new AuthProblem(403,"EMAIL_UNVERIFIED");
        return newSession(user.id(),UUID.randomUUID());
    }
    private Session newSession(UUID user,UUID family) {
        String refresh=crypto.token();
        db.update("INSERT INTO refresh_sessions(id,user_id,family_id,token_hash,issued_at,expires_at) VALUES (?,?,?,?,now(),now()+interval '30 days')",
                UUID.randomUUID(),user,family,crypto.hash(refresh));
        return new Session(access(user),refresh);
    }
    private String access(UUID user) {
        Instant now=Instant.now();
        JwtClaimsSet claims=JwtClaimsSet.builder().issuer(issuer).audience(List.of("jalish-web"))
                .subject(user.toString()).issuedAt(now).notBefore(now).expiresAt(now.plusSeconds(900))
                .id(UUID.randomUUID().toString()).build();
        return jwt.encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).keyId(kid).build(),claims)).getTokenValue();
    }
    @Transactional
    public RefreshResult refresh(String token) {
        if (token==null || token.isBlank()) return new RefreshResult(null,"INVALID_REFRESH");
        var rows=db.query("SELECT id,user_id,family_id,expires_at,consumed_at,revoked_at FROM refresh_sessions WHERE token_hash=? FOR UPDATE",
                (rs,n)->new RefreshRow(UUID.fromString(rs.getString(1)),UUID.fromString(rs.getString(2)),UUID.fromString(rs.getString(3)),
                        rs.getTimestamp(4).toInstant(),rs.getTimestamp(5)==null?null:rs.getTimestamp(5).toInstant(),
                        rs.getTimestamp(6)==null?null:rs.getTimestamp(6).toInstant()),crypto.hash(token));
        if (rows.isEmpty()) return new RefreshResult(null,"INVALID_REFRESH");
        RefreshRow row=rows.getFirst();
        if (row.consumedAt()!=null) {
            db.update("UPDATE refresh_sessions SET revoked_at=now() WHERE family_id=? AND revoked_at IS NULL",row.familyId());
            return new RefreshResult(null,"REFRESH_REUSED");
        }
        if (row.revokedAt()!=null || !row.expiresAt().isAfter(Instant.now())) return new RefreshResult(null,"INVALID_REFRESH");
        if (!active(row.userId())) return new RefreshResult(null,"INVALID_REFRESH");
        db.update("UPDATE refresh_sessions SET consumed_at=now() WHERE id=?",row.id());
        return new RefreshResult(newSession(row.userId(),row.familyId()),null);
    }
    @Transactional
    public void logout(String token) {
        if (token==null || token.isBlank()) return;
        List<UUID> families=db.queryForList("SELECT family_id FROM refresh_sessions WHERE token_hash=?",UUID.class,crypto.hash(token));
        if (!families.isEmpty()) db.update("UPDATE refresh_sessions SET revoked_at=now() WHERE family_id=? AND revoked_at IS NULL",families.getFirst());
    }
    public boolean active(UUID user) {
        return Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS(SELECT 1 FROM app_users WHERE id=? AND disabled_at IS NULL AND email_confirmed=true)",Boolean.class,user));
    }
    public void requireActive(UUID user) { if (!active(user)) throw new AuthProblem(401,"UNAUTHORIZED"); }
    public void requireRole(UUID user,String role) {
        requireActive(user);
        if (!Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS(SELECT 1 FROM user_roles WHERE user_id=? AND role=?)",Boolean.class,user,role)))
            throw new AuthProblem(403,"FORBIDDEN");
    }
    public void requireLearningProfile(UUID user,String knownLanguage,String targetLanguage) {
        requireRole(user,"learner");
        var rows=db.query("""
            SELECT known_language,target_language,onboarding_completed_at IS NOT NULL,
                   timezone IS NOT NULL,daily_goal_minutes IS NOT NULL
            FROM user_profiles WHERE user_id=?
            """,(rs,n)->new Object[]{rs.getString(1),rs.getString(2),rs.getBoolean(3),
                    rs.getBoolean(4),rs.getBoolean(5)},user);
        if (rows.isEmpty() || !Boolean.TRUE.equals(rows.getFirst()[2])
                || !Boolean.TRUE.equals(rows.getFirst()[3]) || !Boolean.TRUE.equals(rows.getFirst()[4]))
            throw new AuthProblem(403,"PROFILE_INCOMPLETE");
        Object[] profile=rows.getFirst();
        if (!knownLanguage.equals(profile[0]) || !targetLanguage.equals(profile[1]))
            throw new AuthProblem(403,"DIRECTION_UNAVAILABLE");
    }
    public Profile me(UUID user) {
        requireActive(user);
        return db.queryForObject("SELECT u.id,u.normalized_email,p.known_language,p.target_language,p.english_level,p.japanese_level,p.timezone,p.daily_goal_minutes,p.version FROM app_users u JOIN user_profiles p ON p.user_id=u.id WHERE u.id=?",
                (rs,n)->new Profile(UUID.fromString(rs.getString(1)),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5),rs.getString(6),rs.getString(7),
                        (Integer)rs.getObject(8),rs.getLong(9)),user);
    }
    @Transactional
    public Profile updateMe(UUID user,ProfileUpdate input) {
        requireActive(user);
        if (input==null || input.version()<0 || input.knownLanguage()==null || input.targetLanguage()==null ||
                !List.of("en","ja").contains(input.knownLanguage()) || !List.of("en","ja").contains(input.targetLanguage()) ||
                input.knownLanguage().equals(input.targetLanguage()) ||
                (input.englishLevel()!=null && !List.of("A2","B1","B2","C1").contains(input.englishLevel())) ||
                (input.japaneseLevel()!=null && !List.of("N5","N4","N3","N2","N1").contains(input.japaneseLevel())) ||
                input.timezone()==null || !ZoneId.getAvailableZoneIds().contains(input.timezone()) ||
                input.dailyGoalMinutes()<5 || input.dailyGoalMinutes()>120)
            throw new AuthProblem(400,"INVALID_PROFILE");
        int changed=db.update("UPDATE user_profiles SET known_language=?,target_language=?,english_level=?,japanese_level=?,timezone=?,daily_goal_minutes=?,onboarding_completed_at=now(),version=version+1 WHERE user_id=? AND version=?",
                input.knownLanguage(),input.targetLanguage(),input.englishLevel(),input.japaneseLevel(),input.timezone(),input.dailyGoalMinutes(),user,input.version());
        if (changed==0) throw new AuthProblem(409,"STALE_PROFILE");
        return me(user);
    }
    private record AccountToken(UUID id,UUID userId,Instant expiresAt,Instant consumedAt) {}
    private record LoginUser(UUID id,String passwordHash,boolean confirmed,boolean disabled) {}
    private record RefreshRow(UUID id,UUID userId,UUID familyId,Instant expiresAt,Instant consumedAt,Instant revokedAt) {}
}
