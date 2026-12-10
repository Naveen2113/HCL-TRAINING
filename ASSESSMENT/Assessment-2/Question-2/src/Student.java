/**
 * Represents a student with academic details and marks in three subjects.
 */
public class Student {

    private final String studentId;
    private final String name;
    private final String department;
    private final int semester;
    private final double subject1Marks;
    private final double subject2Marks;
    private final double subject3Marks;

    public Student(String studentId, String name, String department, int semester,
                   double subject1Marks, double subject2Marks, double subject3Marks) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be null or blank.");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be null or blank.");
        }
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8.");
        }
        validateMarks(subject1Marks, "Subject 1");
        validateMarks(subject2Marks, "Subject 2");
        validateMarks(subject3Marks, "Subject 3");

        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.semester = semester;
        this.subject1Marks = subject1Marks;
        this.subject2Marks = subject2Marks;
        this.subject3Marks = subject3Marks;
    }

    private void validateMarks(double marks, String subjectName) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException(subjectName + " marks must be between 0 and 100.");
        }
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public double getSubject1Marks() {
        return subject1Marks;
    }

    public double getSubject2Marks() {
        return subject2Marks;
    }

    public double getSubject3Marks() {
        return subject3Marks;
    }

    public double getTotalMarks() {
        return subject1Marks + subject2Marks + subject3Marks;
    }

    public double getAverageMarks() {
        return getTotalMarks() / 3.0;
    }

    public double getPercentage() {
        return (getTotalMarks() / 300.0) * 100.0;
    }

    @Override
    public String toString() {
        return String.format(
                "Student[ID=%s, Name=%s, Dept=%s, Sem=%d, Marks=(%.1f, %.1f, %.1f), Total=%.1f, Avg=%.2f, Pct=%.2f%%]",
                studentId, name, department, semester,
                subject1Marks, subject2Marks, subject3Marks,
                getTotalMarks(), getAverageMarks(), getPercentage()
        );
    }
}
