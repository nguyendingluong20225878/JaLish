package app.jalish.api;

import app.jalish.application.DemoDependencyUnavailable;
import app.jalish.application.DemoProblem;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = DemoController.class)
public class ApiErrors {
    @ExceptionHandler(DemoProblem.class)
    public ResponseEntity<ApiErrorResponse> known(DemoProblem ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.status())
                .body(new ApiErrorResponse(ex.code(), ex.getMessage(), RequestCorrelationFilter.id(request)));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> malformed(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse("INVALID_JSON", "Check the request fields.", RequestCorrelationFilter.id(request)));
    }

    @ExceptionHandler(DemoDependencyUnavailable.class)
    public ResponseEntity<ApiErrorResponse> dependencyUnavailable(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiErrorResponse("DEPENDENCY_UNAVAILABLE",
                        "The connected demo is temporarily unavailable. Retry the same request.",
                        RequestCorrelationFilter.id(request)));
    }
}
