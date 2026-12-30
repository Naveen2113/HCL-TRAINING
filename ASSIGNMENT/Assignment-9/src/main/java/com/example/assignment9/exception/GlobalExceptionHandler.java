package com.example.assignment9.exception;

import com.example.assignment9.dto.ApiErrorResponse;
import com.example.assignment9.filter.CorrelationIdFilter;
import com.example.assignment9.logging.LogSanitizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;

/**
 * Centralized API exception handler that returns safe error responses with
 * correlation IDs and prevents internal stack traces or secrets from leaking.
 *
 * <p>To avoid duplicate logging across layers, exceptions already logged inside
 * {@code StudentService} ({@link IllegalArgumentException},
 * {@link StudentNotFoundException}, and {@link ServiceOperationException}) are
 * converted to HTTP responses without re-logging the same failure.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String SAFE_INTERNAL_ERROR =
            "An unexpected internal error occurred. Please reference the correlation ID when contacting support.";

    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleStudentNotFound(StudentNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidInput(IllegalArgumentException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ServiceOperationException.class)
    public ResponseEntity<ApiErrorResponse> handleServiceOperationFailure(ServiceOperationException ex) {
        // Already logged once at ERROR level inside the service layer.
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, SAFE_INTERNAL_ERROR);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        // Never log the raw request body because it may contain credentials or PII.
        logger.warn("Request validation failed: Malformed or unreadable JSON payload");
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Malformed or unreadable request body.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String paramName = LogSanitizer.sanitizeForLog(ex.getName());
        logger.warn("Request validation failed: Invalid parameter type for parameter={}", paramName);
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid value provided for parameter: " + paramName);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleBeanValidation(MethodArgumentNotValidException ex) {
        logger.warn("Request validation failed: Bean validation error count={}", ex.getErrorCount());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Request validation failed.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResourceFound(NoResourceFoundException ex) {
        String resourcePath = LogSanitizer.sanitizeForLog(ex.getResourcePath());
        logger.warn("Resource not found: path={}", resourcePath);
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Resource not found.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(Exception ex) {
        logger.error("Unhandled exception occurred during request processing: errorType={}",
                ex.getClass().getSimpleName(), ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, SAFE_INTERNAL_ERROR);
    }

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(HttpStatus status, String message) {
        String correlationId = MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = "none";
        }
        ApiErrorResponse body = new ApiErrorResponse(Instant.now(), status.value(), message, correlationId);
        return ResponseEntity.status(status).body(body);
    }
}
