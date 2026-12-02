package app.jalish.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

@Component
public class AuthRateLimiter {
    private final JdbcTemplate db;
    private final AuthCryptography crypto;
    public AuthRateLimiter(JdbcTemplate db,AuthCryptography crypto) { this.db=db;this.crypto=crypto; }
    @Transactional(propagation=Propagation.REQUIRES_NEW)
    public int hit(String action,String subject) {
        Integer count=db.queryForObject("""
            INSERT INTO auth_rate_buckets(bucket_key,window_start,attempts) VALUES (?,now(),1)
            ON CONFLICT (bucket_key) DO UPDATE SET
              attempts=CASE WHEN auth_rate_buckets.window_start < now()-interval '15 minutes' THEN 1 ELSE auth_rate_buckets.attempts+1 END,
              window_start=CASE WHEN auth_rate_buckets.window_start < now()-interval '15 minutes' THEN now() ELSE auth_rate_buckets.window_start END
            RETURNING attempts
            """,Integer.class,crypto.hash(action+":"+subject));
        return count==null?0:count;
    }
    @Scheduled(initialDelay=3600000,fixedDelay=3600000)
    public void removeExpiredBuckets() {
        db.update("DELETE FROM auth_rate_buckets WHERE window_start<now()-interval '1 day'");
    }
}
