package student;

/**
 * Represents a student record with ID, name, email, and marks (0-100).
 */
public class Student {

    private final int id;
    private final String name;
    private final String email;
    private final int marks;

    public Student(int id, String name, String email, int marks) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank.");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Student email must be a valid email address.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        this.id = id;
        this.name = name.trim();
        this.email = email.trim();
        this.marks = marks;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getMarks() {
        return marks;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Email: %s | Marks: %d", id, name, email, marks);
    }
}
