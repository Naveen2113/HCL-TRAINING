import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Predicate;

/**
 * Main entry point for the Student Performance Analytics and Management System.
 */
public class StudentManagementSystem {

    private static final String LINE = "=".repeat(118);
    private static final String SUB_LINE = "-".repeat(118);

    public static void main(String[] args) {
        // 1. Display application title
        printHeader("STUDENT PERFORMANCE ANALYTICS AND MANAGEMENT SYSTEM");

        // 2. Load immutable student records using List.of()
        List<Student> students = loadStudents();
        System.out.println("Loaded " + students.size() + " immutable student records successfully.");

        StudentAnalytics analytics = new StudentAnalytics();

        // 3. Display all student records
        printSection("1. ALL STUDENT RECORDS");
        printStudentTable(students);

        // 4. Filter students scoring above 75% using Predicate and Streams
        printSection("2. STUDENTS SCORING ABOVE 75%");
        Predicate<Student> above75Percent = student -> student.getPercentage() > 75.0;
        List<Student> highScorers = analytics.filterStudents(students, above75Percent);
        if (highScorers.isEmpty()) {
            System.out.println("No students scored above 75%.");
        } else {
            printStudentTable(highScorers);
            System.out.println("Total High Scorers (> 75%): " + highScorers.size());
        }

        // 5. Calculate overall average marks using mapToDouble(), average(), OptionalDouble
        printSection("3. OVERALL AVERAGE PERFORMANCE");
        OptionalDouble overallAvgMarks = analytics.calculateOverallAverageMarks(students);
        OptionalDouble overallAvgPct = analytics.calculateOverallAveragePercentage(students);
        overallAvgMarks.ifPresentOrElse(
                avg -> System.out.printf("Overall Average Total Marks : %.2f / 300.00%n", avg),
                () -> System.out.println("Overall Average Total Marks : Unavailable (no records)")
        );
        overallAvgPct.ifPresentOrElse(
                pct -> System.out.printf("Overall Average Percentage  : %.2f%%%n", pct),
                () -> System.out.println("Overall Average Percentage  : Unavailable (no records)")
        );

        // 6. Identify the topper using Stream API and Comparator
        printSection("4. OVERALL TOPPER");
        Optional<Student> topper = analytics.findTopper(students);
        topper.ifPresentOrElse(
                t -> {
                    System.out.println("Topper Details:");
                    System.out.println("  " + t);
                },
                () -> System.out.println("No topper found.")
        );

        // 7. Group students by department using Collectors.groupingBy()
        printSection("5. DEPARTMENT-WISE STUDENT GROUPING");
        Map<String, List<Student>> byDepartment = analytics.groupByDepartment(students);
        byDepartment.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    System.out.println("\nDepartment: " + entry.getKey() + " (" + entry.getValue().size() + " students)");
                    entry.getValue().forEach(student -> System.out.println("  - " + student));
                });

        // 8. Display students sorted by total marks in descending order
        printSection("6. STUDENT RANKING (SORTED BY TOTAL MARKS DESCENDING)");
        List<Student> rankedStudents = analytics.sortByTotalMarksDescending(students);
        printRankedTable(rankedStudents);

        // 9. Demonstrate Optional student searching
        printSection("7. OPTIONAL STUDENT SEARCH DEMONSTRATION");
        demonstrateOptionalSearch(analytics, students, "STU104");
        demonstrateOptionalSearch(analytics, students, "STU999");

        // 10. Generate department-wise performance report asynchronously
        printSection("8. ASYNCHRONOUS DEPARTMENT-WISE PERFORMANCE REPORT");
        System.out.println("Starting asynchronous department-wise performance report generation...");
        CompletableFuture<List<PerformanceReport>> reportFuture = analytics.generateDepartmentReportsAsync(students)
                .exceptionally(ex -> {
                    System.err.println("Error generating report asynchronously: " + ex.getMessage());
                    return List.of();
                });

        System.out.println("Main thread is waiting for the asynchronous report to complete...");
        try {
            List<PerformanceReport> reports = reportFuture.join();
            printDepartmentReportTable(reports);
        } catch (CompletionException ex) {
            System.err.println("Failed to retrieve report: " + ex.getMessage());
        }

        // 11. Display final completion message
        printHeader("APPLICATION EXECUTION COMPLETED SUCCESSFULLY");
    }

    private static List<Student> loadStudents() {
        return List.of(
                new Student("STU101", "Aarav Sharma", "Computer Science", 4, 88.0, 91.5, 85.0),
                new Student("STU102", "Priya Nair", "Computer Science", 6, 94.0, 89.0, 92.5),
                new Student("STU103", "Rohan Verma", "Information Technology", 4, 76.0, 80.5, 74.0),
                new Student("STU104", "Sneha Iyer", "Information Technology", 6, 85.0, 88.0, 84.5),
                new Student("STU105", "Karthik Reddy", "Electronics", 5, 72.0, 68.5, 75.0),
                new Student("STU106", "Ananya Gupta", "Electronics", 3, 81.0, 79.0, 83.5),
                new Student("STU107", "Vikram Singh", "Mechanical", 5, 65.0, 70.0, 62.5),
                new Student("STU108", "Meera Krishnan", "Mechanical", 7, 78.0, 74.5, 80.0),
                new Student("STU109", "Siddharth Joshi", "Civil", 3, 60.0, 64.0, 58.5),
                new Student("STU110", "Divya Menon", "Civil", 5, 73.5, 71.0, 69.5),
                new Student("STU111", "Aditya Kulkarni", "Computer Science", 2, 79.0, 82.0, 77.5),
                new Student("STU112", "Neha Deshmukh", "Information Technology", 2, 69.0, 72.5, 70.0)
        );
    }

    private static void demonstrateOptionalSearch(StudentAnalytics analytics, List<Student> students, String searchId) {
        System.out.println("\nSearching for Student ID: " + searchId);
        Optional<Student> result = analytics.findStudentById(students, searchId);

        if (result.isPresent()) {
            System.out.println("  Record Found : " + result.get());
        } else {
            System.out.println("  Record Found : No student found with ID " + searchId);
        }

        // Using orElse()
        Student defaultFallback = new Student("N/A", "Guest Student", "Unassigned", 1, 0, 0, 0);
        Student resolvedWithOrElse = result.orElse(defaultFallback);
        System.out.println("  orElse()     : " + resolvedWithOrElse.getName() + " (" + resolvedWithOrElse.getDepartment() + ")");

        // Using orElseGet()
        String resolvedMessage = result
                .map(s -> "Verified Student: " + s.getName() + " - " + String.format("%.2f%%", s.getPercentage()))
                .orElseGet(() -> "Generated Notice: Student ID " + searchId + " is not enrolled.");
        System.out.println("  orElseGet()  : " + resolvedMessage);
    }

    private static void printHeader(String title) {
        System.out.println("\n" + LINE);
        System.out.println("  " + title);
        System.out.println(LINE);
    }

    private static void printSection(String sectionTitle) {
        System.out.println("\n" + SUB_LINE);
        System.out.println("  " + sectionTitle);
        System.out.println(SUB_LINE);
    }

    private static void printStudentTable(List<Student> students) {
        System.out.printf("%-8s | %-18s | %-22s | %-4s | %-6s | %-6s | %-6s | %-7s | %-7s | %-10s%n",
                "ID", "Name", "Department", "Sem", "Sub 1", "Sub 2", "Sub 3", "Total", "Avg", "Percentage");
        System.out.println(SUB_LINE);
        for (Student s : students) {
            System.out.printf("%-8s | %-18s | %-22s | %-4d | %-6.1f | %-6.1f | %-6.1f | %-7.1f | %-7.2f | %-10s%n",
                    s.getStudentId(), s.getName(), s.getDepartment(), s.getSemester(),
                    s.getSubject1Marks(), s.getSubject2Marks(), s.getSubject3Marks(),
                    s.getTotalMarks(), s.getAverageMarks(), String.format("%.2f%%", s.getPercentage()));
        }
    }

    private static void printRankedTable(List<Student> rankedStudents) {
        System.out.printf("%-5s | %-8s | %-18s | %-22s | %-8s | %-10s%n",
                "Rank", "ID", "Name", "Department", "Total", "Percentage");
        System.out.println("-".repeat(85));
        int rank = 1;
        for (Student s : rankedStudents) {
            System.out.printf("%-5d | %-8s | %-18s | %-22s | %-8.1f | %-10s%n",
                    rank++, s.getStudentId(), s.getName(), s.getDepartment(),
                    s.getTotalMarks(), String.format("%.2f%%", s.getPercentage()));
        }
    }

    private static void printDepartmentReportTable(List<PerformanceReport> reports) {
        System.out.println();
        System.out.printf("%-22s | %-8s | %-10s | %-10s | %-10s | %-25s | %-18s%n",
                "Department", "Students", "Avg Marks", "Highest", "Lowest", "Department Topper", "Category");
        System.out.println(SUB_LINE);
        reports.forEach(System.out::println);
    }
}
