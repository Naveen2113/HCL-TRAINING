package com.example.booksapi.exception;

/**
 * Thrown when a unique business constraint is violated (mapped to HTTP 409).
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
