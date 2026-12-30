package com.example.assignment10.srp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BAD DESIGN EXAMPLE (EDUCATIONAL ONLY — DO NOT USE IN APPLICATION WORKFLOW).
 *
 * <p>This class violates the Single Responsibility Principle (SRP) because it has
 * THREE distinct responsibilities and therefore THREE separate reasons to change:
 * <ol>
 *   <li><b>Validation:</b> If student validation rules change (e.g. marks range or email format),
 *       this class must be modified.</li>
 *   <li><b>Persistence:</b> If storage changes (e.g. from in-memory List to JPA/PostgreSQL),
 *       this class must be modified.</li>
 *   <li><b>Notification:</b> If email formatting or the email provider changes,
 *       this class must be modified.</li>
 * </ol>
 *
 * <p>Problems caused by this design:
 * <ul>
 *   <li>Hard to unit test each responsibility in isolation.</li>
 *   <li>High risk of breaking email or persistence logic when updating validation rules.</li>
 *   <li>Tightly coupled to concrete storage and email implementation details.</li>
 * </ul>
 *
 * <p>See the refactored classes in this package: {@link StudentValidator},
 * {@link StudentRepository}, {@link StudentEmailService}, and {@link StudentService}.
 */
public class StudentManager {

    private final List<StudentRecord> database = new ArrayList<>();
    private final List<String> sentEmails = new ArrayList<>();

    public StudentRecord registerStudent(String name, String email, int marks) {
        // Responsibility 1: Input Validation
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (email == null || !email.contains("@") || email.isBlank()) {
            throw new IllegalArgumentException("Student email must be valid");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }

        // Responsibility 2: Database Persistence (hard-coded directly here)
        StudentRecord student = new StudentRecord(name.trim(), email.trim(), marks);
        database.add(student);

        // Responsibility 3: Email Notification (hard-coded directly here)
        String message = "Welcome " + student.name() + "! You scored " + student.marks() + " marks.";
        sentEmails.add("To: " + student.email() + " | Body: " + message);

        return student;
    }

    public List<StudentRecord> getDatabase() {
        return Collections.unmodifiableList(database);
    }

    public List<String> getSentEmails() {
        return Collections.unmodifiableList(sentEmails);
    }
}
