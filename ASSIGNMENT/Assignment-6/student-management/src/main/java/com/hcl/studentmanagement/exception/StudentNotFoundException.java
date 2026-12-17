package com.hcl.studentmanagement.exception;

/**
 * Thrown when a requested student record cannot be found by ID.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long id) {
        super("Student not found with id: " + id);
    }

    public StudentNotFoundException(String message) {
        super(message);
    }
}
