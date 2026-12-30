package com.example.assignment10.srp;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Single responsibility: validates student input rules.
 *
 * <p>Reason to change: only when student validation business rules change.
 */
@Component("srpStudentValidator")
public class StudentValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public void validate(StudentRecord student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null");
        }
        if (student.name() == null || student.name().isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (student.email() == null || !EMAIL_PATTERN.matcher(student.email().trim()).matches()) {
            throw new IllegalArgumentException("Student email must be a valid email address");
        }
        if (student.marks() < 0 || student.marks() > 100) {
            throw new IllegalArgumentException("Student marks must be between 0 and 100");
        }
    }
}
