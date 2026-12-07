package ma.enset.exam.transfer.api;

import java.time.Instant;
import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TransferExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleInvalidTransfer(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ApiError(Instant.now(), exception.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> handleInvalidTransition(IllegalStateException exception) {
        return ResponseEntity.badRequest().body(new ApiError(Instant.now(), exception.getMessage()));
    }

    @ExceptionHandler(TransferNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(TransferNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(Instant.now(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleInvalidRequest(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " : " + error.getDefaultMessage())
                .orElse("Requête invalide.");
        return ResponseEntity.badRequest().body(new ApiError(Instant.now(), message));
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<ApiError> handleCommandFailure(CommandExecutionException exception) {
        Throwable cause = exception.getCause();
        if (cause instanceof IllegalArgumentException || cause instanceof IllegalStateException) {
            return ResponseEntity.badRequest().body(new ApiError(Instant.now(), cause.getMessage()));
        }
        return ResponseEntity.internalServerError()
                .body(new ApiError(Instant.now(), "Impossible de traiter la commande de virement."));
    }
}
