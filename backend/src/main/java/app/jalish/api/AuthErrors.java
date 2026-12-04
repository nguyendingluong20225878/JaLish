package app.jalish.api;

import app.jalish.application.AuthProblem;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes=AuthController.class)
public class AuthErrors {
    @ExceptionHandler(AuthProblem.class)
    public ResponseEntity<ApiErrorResponse> known(AuthProblem error, HttpServletRequest request) {
        return ResponseEntity.status(error.status()).header(HttpHeaders.CACHE_CONTROL,"no-store")
                .headers(headers -> { if (error.status()==429) headers.set(HttpHeaders.RETRY_AFTER,"900"); })
                .body(new ApiErrorResponse(error.code(),error.code(),RequestCorrelationFilter.id(request)));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> malformed(HttpServletRequest request) {
        return ResponseEntity.badRequest().header(HttpHeaders.CACHE_CONTROL,"no-store")
                .body(new ApiErrorResponse("INVALID_JSON","Check the request fields.",RequestCorrelationFilter.id(request)));
    }
}
