package com.example.assignment10.builder;

import java.util.Objects;

/**
 * Immutable Student domain object constructed using {@link StudentBuilder}.
 *
 * <p>Avoids telescoping constructors when an object has many optional and required fields.
 */
public final class Student {

    private final Long id;
    private final String name;
    private final String email;
    private final String department;
    private final int marks;
    private final String phoneNumber;

    Student(StudentBuilder builder) {
        this.id = builder.getId();
        this.name = builder.getName();
        this.email = builder.getEmail();
        this.department = builder.getDepartment();
        this.marks = builder.getMarks();
        this.phoneNumber = builder.getPhoneNumber();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public int getMarks() {
        return marks;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Student student)) {
            return false;
        }
        return marks == student.marks
                && Objects.equals(id, student.id)
                && Objects.equals(name, student.name)
                && Objects.equals(email, student.email)
                && Objects.equals(department, student.department)
                && Objects.equals(phoneNumber, student.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email, department, marks, phoneNumber);
    }

    @Override
    public String toString() {
        return "Student{id=" + id
                + ", name='" + name + '\''
                + ", email='" + email + '\''
                + ", department='" + department + '\''
                + ", marks=" + marks
                + ", phoneNumber='" + phoneNumber + '\''
                + '}';
    }
}
