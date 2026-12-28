package com.example.assignment8.exception;

/**
 * Exception thrown when a requested student cannot be found by ID.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long id) {
        super("Student not found with id: " + id);
    }

    public StudentNotFoundException(String message) {
        super(message);
    }
}
