package app.jalish.api;

import app.jalish.application.AuthProblem;
import app.jalish.application.LearningDependencyUnavailable;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Errors of the attempt endpoint only; every response is personal and therefore no-store. */
@RestControllerAdvice(assignableTypes=LearningAttemptController.class)
public class LearningAttemptErrors {
    private static ResponseEntity<ApiErrorResponse> error(int status,String code,String message,HttpServletRequest request) {
        return ResponseEntity.status(status).header(HttpHeaders.CACHE_CONTROL,"no-store")
                .body(new ApiErrorResponse(code,message,RequestCorrelationFilter.id(request)));
    }
    @ExceptionHandler(AuthProblem.class)
    public ResponseEntity<ApiErrorResponse> known(AuthProblem problem,HttpServletRequest request) {
        return error(problem.status(),problem.code(),problem.code(),request);
    }
    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,
        JsonProcessingException.class})
    public ResponseEntity<ApiErrorResponse> malformed(HttpServletRequest request) {
        return error(400,"INVALID_JSON","Check the request fields.",request);
    }
    /** The service also maps commit failures here, because the outcome is then unknown to the client. */
    @ExceptionHandler(LearningDependencyUnavailable.class)
    public ResponseEntity<ApiErrorResponse> dependencyUnavailable(HttpServletRequest request) {
        return error(503,"DEPENDENCY_UNAVAILABLE",
                "The attempt could not be confirmed. Retry with the same attemptId and answer.",request);
    }
}
