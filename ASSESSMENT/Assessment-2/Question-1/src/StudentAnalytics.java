import java.util.Collections;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Provides Stream-based analytics and asynchronous reporting for student records.
 */
public class StudentAnalytics {

    /**
     * Filters students matching the given predicate.
     */
    public List<Student> filterStudents(List<Student> students, Predicate<Student> predicate) {
        return students.stream()
                .filter(predicate)
                .toList();
    }

    /**
     * Calculates overall average total marks across all students.
     */
    public OptionalDouble calculateOverallAverageMarks(List<Student> students) {
        return students.stream()
                .mapToDouble(Student::getTotalMarks)
                .average();
    }

    /**
     * Calculates overall average percentage across all students.
     */
    public OptionalDouble calculateOverallAveragePercentage(List<Student> students) {
        return students.stream()
                .mapToDouble(Student::getPercentage)
                .average();
    }

    /**
     * Finds the student with the highest total marks.
     */
    public Optional<Student> findTopper(List<Student> students) {
        return students.stream()
                .max(Comparator.comparingDouble(Student::getTotalMarks));
    }

    /**
     * Groups students by their department.
     */
    public Map<String, List<Student>> groupByDepartment(List<Student> students) {
        return students.stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,
                        Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList)
                ));
    }

    /**
     * Returns a new immutable list of students sorted by total marks in descending order.
     */
    public List<Student> sortByTotalMarksDescending(List<Student> students) {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::getTotalMarks).reversed())
                .toList();
    }

    /**
     * Searches for a student by ID (case-insensitive) and returns an Optional.
     */
    public Optional<Student> findStudentById(List<Student> students, String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return Optional.empty();
        }
        return students.stream()
                .filter(student -> student.getStudentId().equalsIgnoreCase(studentId.trim()))
                .findFirst();
    }

    /**
     * Generates department-wise performance reports using Java Streams and Collectors.
     */
    public List<PerformanceReport> generateDepartmentReports(List<Student> students) {
        Map<String, List<Student>> groupedByDept = groupByDepartment(students);

        return groupedByDept.entrySet().stream()
                .map(entry -> buildDepartmentReport(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingDouble(PerformanceReport::getAverageMarks).reversed())
                .toList();
    }

    /**
     * Generates the department-wise performance report asynchronously using CompletableFuture.
     */
    public CompletableFuture<List<PerformanceReport>> generateDepartmentReportsAsync(List<Student> students) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Simulate report processing time
                Thread.sleep(600);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Report generation was interrupted.", e);
            }
            return generateDepartmentReports(students);
        });
    }

    private PerformanceReport buildDepartmentReport(String department, List<Student> deptStudents) {
        DoubleSummaryStatistics stats = deptStudents.stream()
                .collect(Collectors.summarizingDouble(Student::getTotalMarks));

        Student topper = deptStudents.stream()
                .max(Comparator.comparingDouble(Student::getTotalMarks))
                .orElse(null);

        double avgPercentage = (stats.getAverage() / 300.0) * 100.0;
        String category = determinePerformanceCategory(avgPercentage);

        return new PerformanceReport(
                department,
                stats.getCount(),
                stats.getAverage(),
                stats.getMax(),
                stats.getMin(),
                topper,
                category
        );
    }

    private String determinePerformanceCategory(double avgPercentage) {
        if (avgPercentage >= 80.0) {
            return "Excellent";
        } else if (avgPercentage >= 70.0) {
            return "Good";
        } else if (avgPercentage >= 60.0) {
            return "Average";
        } else {
            return "Needs Improvement";
        }
    }
}
