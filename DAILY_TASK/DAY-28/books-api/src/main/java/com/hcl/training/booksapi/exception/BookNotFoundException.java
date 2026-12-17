package com.hcl.training.booksapi.exception;

/**
 * Exception thrown when a requested book ID does not exist in storage.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Book not found with id: " + id);
    }
}
