package com.example.assignment10.srp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentValidatorTest {

    private StudentValidator validator;

    @BeforeEach
    void setUp() {
        validator = new StudentValidator();
    }

    @Test
    void validate_validStudent_passes() {
        StudentRecord student = new StudentRecord("Arun", "arun@example.com", 85);
        assertDoesNotThrow(() -> validator.validate(student));
    }

    @Test
    void validate_nullStudent_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void validate_blankName_throwsException(String name) {
        StudentRecord student = new StudentRecord(name, "arun@example.com", 85);
        assertThrows(IllegalArgumentException.class, () -> validator.validate(student));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"not-an-email", "missing@domain", "@example.com"})
    void validate_invalidEmail_throwsException(String email) {
        StudentRecord student = new StudentRecord("Arun", email, 85);
        assertThrows(IllegalArgumentException.class, () -> validator.validate(student));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -50, 101, 150})
    void validate_marksOutOfRange_throwsException(int marks) {
        StudentRecord student = new StudentRecord("Arun", "arun@example.com", marks);
        assertThrows(IllegalArgumentException.class, () -> validator.validate(student));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 50, 100})
    void validate_boundaryMarks_passes(int marks) {
        StudentRecord student = new StudentRecord("Arun", "arun@example.com", marks);
        assertDoesNotThrow(() -> validator.validate(student));
    }
}
