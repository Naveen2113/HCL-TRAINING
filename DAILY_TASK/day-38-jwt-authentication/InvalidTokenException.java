package com.example.booksapi.exception;

/**
 * Thrown when a JWT or refresh token is missing, invalid, expired, revoked, or reused.
 * Mapped to HTTP 401 Unauthorized by {@link ApiExceptionHandler}.
 */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String message) {
        super(message);
    }
}
