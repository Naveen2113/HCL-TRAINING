package com.example.assignment9.exception;

/**
 * Exception representing an unexpected service-layer failure (for example,
 * a database or infrastructure error) that has already been logged securely
 * at the service boundary.
 */
public class ServiceOperationException extends RuntimeException {

    public ServiceOperationException(String safeMessage, Throwable cause) {
        super(safeMessage, cause);
    }
}
