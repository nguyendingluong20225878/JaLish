package app.jalish.infrastructure;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VerificationMailWorkerLogTest {
    @Test void retryAndExhaustionLogOnlyAllowlistedFields() {
        Logger logger=(Logger) LoggerFactory.getLogger(VerificationMailWorker.class);
        ListAppender<ILoggingEvent> captured=new ListAppender<>();
        captured.start();logger.addAppender(captured);
        try {
            UUID messageId=UUID.randomUUID();
            String privateText="person@example.invalid token-fixture-private-value";
            Exception failure=new IllegalStateException(privateText);
            VerificationMailWorker.logFailure(messageId,1,failure);
            VerificationMailWorker.logFailure(messageId,5,failure);
            assertEquals(2,captured.list.size());
            assertEquals(Level.WARN,captured.list.get(0).getLevel());
            assertEquals(Level.ERROR,captured.list.get(1).getLevel());
            for (ILoggingEvent event:captured.list) {
                String line=event.getFormattedMessage();
                assertTrue(line.contains(messageId.toString()));
                assertTrue(line.contains("IllegalStateException"));
                assertFalse(line.contains(privateText));
                assertFalse(line.contains("person@example.invalid"));
                assertFalse(line.contains("token-fixture-private-value"));
                assertEquals(null,event.getThrowableProxy());
            }
        } finally {
            logger.detachAppender(captured);captured.stop();
        }
    }
}
