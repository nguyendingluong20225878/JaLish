package app.jalish.api;

import app.jalish.application.AuthProblem;
import app.jalish.application.LearningDependencyUnavailable;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes={ContentController.class,LearningContentController.class,LearningUnitController.class})
public class ContentErrors {
    @ExceptionHandler(AuthProblem.class)
    public ResponseEntity<ApiErrorResponse> known(AuthProblem error, HttpServletRequest request) {
        return ResponseEntity.status(error.status()).header(HttpHeaders.CACHE_CONTROL,"no-store")
                .body(new ApiErrorResponse(error.code(),error.code(),RequestCorrelationFilter.id(request)));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> malformed(HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ApiErrorResponse("INVALID_JSON","Check the request fields.",RequestCorrelationFilter.id(request)));
    }
    @ExceptionHandler(LearningDependencyUnavailable.class)
    public ResponseEntity<ApiErrorResponse> dependencyUnavailable(HttpServletRequest request) {
        return ResponseEntity.status(503).header(HttpHeaders.CACHE_CONTROL,"no-store")
                .body(new ApiErrorResponse("DEPENDENCY_UNAVAILABLE",
                        "The learning unit is temporarily unavailable. Retry later.",RequestCorrelationFilter.id(request)));
    }
}
