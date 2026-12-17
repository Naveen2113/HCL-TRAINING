package com.hcl.studentmanagement.exception;

/**
 * Thrown when attempting to create or update a student with an email that already exists.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A student with email '" + email + "' already exists");
    }
}
