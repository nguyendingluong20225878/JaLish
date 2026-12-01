package app.jalish.api;

import app.jalish.application.DemoProblem;
import java.util.UUID;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = DemoController.class)
public class ApiErrors {
    @ExceptionHandler(DemoProblem.class)
    public ResponseEntity<ApiErrorResponse> known(DemoProblem ex) {
        return ResponseEntity.status(ex.status())
                .body(new ApiErrorResponse(ex.code(), ex.getMessage(), UUID.randomUUID()));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> malformed() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse("INVALID_JSON", "Check the request fields.", UUID.randomUUID()));
    }

    @ExceptionHandler({DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    public ResponseEntity<ApiErrorResponse> dependencyUnavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiErrorResponse("DEPENDENCY_UNAVAILABLE",
                        "The connected demo is temporarily unavailable. Retry the same request.",
                        UUID.randomUUID()));
    }
}
