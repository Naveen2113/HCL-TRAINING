package com.example.booksapi.exception;

/**
 * Checked business exception demonstrating Spring @Transactional(rollbackFor = ...) rollback rules.
 * Mapped to HTTP 409 Conflict.
 */
public class BookBorrowException extends Exception {
    public BookBorrowException(String message) {
        super(message);
    }
}
