package com.example.assignment10.builder;

import java.util.regex.Pattern;

/**
 * Builder for creating {@link Student} instances in a readable, step-by-step manner.
 *
 * <p>Example usage:
 * <pre>{@code
 * Student student = StudentBuilder.builder()
 *     .name("Arun")
 *     .email("arun@example.com")
 *     .department("Computer Science")
 *     .marks(85)
 *     .build();
 * }</pre>
 *
 * <p>Required fields validated in {@link #build()}: {@code name}, {@code email},
 * and {@code department}. Marks must be in the range {@code 0..100}.
 */
public class StudentBuilder {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Long id;
    private String name;
    private String email;
    private String department;
    private int marks;
    private String phoneNumber;

    private StudentBuilder() {
    }

    public static StudentBuilder builder() {
        return new StudentBuilder();
    }

    public StudentBuilder id(Long id) {
        this.id = id;
        return this;
    }

    public StudentBuilder name(String name) {
        this.name = name;
        return this;
    }

    public StudentBuilder email(String email) {
        this.email = email;
        return this;
    }

    public StudentBuilder department(String department) {
        this.department = department;
        return this;
    }

    public StudentBuilder marks(int marks) {
        this.marks = marks;
        return this;
    }

    public StudentBuilder phoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public Student build() {
        if (name == null || name.isBlank()) {
            throw new IllegalStateException("Student name is required");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalStateException("A valid student email is required");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalStateException("Student department is required");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalStateException("Student marks must be between 0 and 100");
        }

        this.name = this.name.trim();
        this.email = this.email.trim();
        this.department = this.department.trim();
        this.phoneNumber = this.phoneNumber != null ? this.phoneNumber.trim() : null;

        return new Student(this);
    }

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getEmail() {
        return email;
    }

    String getDepartment() {
        return department;
    }

    int getMarks() {
        return marks;
    }

    String getPhoneNumber() {
        return phoneNumber;
    }
}
