package app.jalish.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestCorrelationFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestCorrelationFilter.class);
    private static final String ATTRIBUTE = RequestCorrelationFilter.class.getName() + ".requestId";
    public static final String HEADER = "X-Request-Id";

    static UUID id(HttpServletRequest request) {
        Object value = request.getAttribute(ATTRIBUTE);
        return value instanceof UUID id ? id : UUID.randomUUID();
    }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                              FilterChain chain) throws ServletException, IOException {
        UUID requestId = UUID.randomUUID();
        long started = System.nanoTime();
        request.setAttribute(ATTRIBUTE, requestId);
        response.setHeader(HEADER, requestId.toString());
        MDC.put("requestId", requestId.toString());
        try {
            chain.doFilter(request, response);
        } finally {
            try {
                long durationMs = (System.nanoTime() - started) / 1_000_000;
                log.info("request_complete method={} status={} durationMs={}", request.getMethod(), response.getStatus(), durationMs);
            } finally {
                MDC.remove("requestId");
            }
        }
    }
}
