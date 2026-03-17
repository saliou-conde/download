package de.inasys.download.handler;

import org.springframework.core.io.buffer.DataBufferLimitException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
public class GlobalExceptionHandling {

    private static final String EXCEEDED_LIMIT_MAX = "Exceeded limit on max bytes to buffer : 262144";
    public static final String RESOURCE_NOT_FOUND_PLEASE_CHECK_THE_URL_AND_TRY_AGAIN = "Resource not found. Please check the URL and try again.";

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ProblemDetail> handleNullPointerException(NullPointerException ex) {
        return generateResponseEntity( ex.getMessage(), INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<ProblemDetail> handleWebClientResponseException(WebClientResponseException ex) {
        return generateResponseEntity( ex.getMessage(), NOT_FOUND, RESOURCE_NOT_FOUND_PLEASE_CHECK_THE_URL_AND_TRY_AGAIN);
    }

    @ExceptionHandler(DataBufferLimitException.class)
    public ResponseEntity<ProblemDetail> handleDataBufferLimitException(DataBufferLimitException ex) {
        return generateResponseEntity( ex.getMessage(), INTERNAL_SERVER_ERROR, EXCEEDED_LIMIT_MAX);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        var errors = new HashMap<String, Object>();
        exception.getBindingResult().getFieldErrors().forEach(fieldError ->
                errors.put(fieldError.getField(), fieldError.getDefaultMessage()));
        exception.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        var message = "Validation failed for request body. Please check the input values.";
        var status = BAD_REQUEST;
        var problemDetail = generateProblemDetail(message, status, null, errors);
        return new ResponseEntity<>(problemDetail, status);
    }

    private ResponseEntity<ProblemDetail> generateResponseEntity(String message, HttpStatus status, String description) {
        var problemDetail = generateProblemDetail(message, status, description, null);
        return new ResponseEntity<>(problemDetail, status);
    }

    private ProblemDetail generateProblemDetail(String message, HttpStatus status, String title, Map<String, Object> properties) {
        var problemDetail = ProblemDetail.forStatusAndDetail(status, message);
        problemDetail.setTitle(Optional.ofNullable(title).orElse(status.getReasonPhrase()));
        problemDetail.setProperties(Optional.ofNullable(properties).orElseGet(HashMap::new));
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }

}

