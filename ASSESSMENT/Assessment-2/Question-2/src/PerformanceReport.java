/**
 * Represents a department-wise performance summary report.
 */
public class PerformanceReport {

    private final String departmentName;
    private final long totalStudents;
    private final double averageMarks;
    private final double highestMarks;
    private final double lowestMarks;
    private final Student departmentTopper;
    private final String performanceCategory;

    public PerformanceReport(String departmentName, long totalStudents, double averageMarks,
                             double highestMarks, double lowestMarks,
                             Student departmentTopper, String performanceCategory) {
        this.departmentName = departmentName;
        this.totalStudents = totalStudents;
        this.averageMarks = averageMarks;
        this.highestMarks = highestMarks;
        this.lowestMarks = lowestMarks;
        this.departmentTopper = departmentTopper;
        this.performanceCategory = performanceCategory;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public double getAverageMarks() {
        return averageMarks;
    }

    public double getHighestMarks() {
        return highestMarks;
    }

    public double getLowestMarks() {
        return lowestMarks;
    }

    public Student getDepartmentTopper() {
        return departmentTopper;
    }

    public String getPerformanceCategory() {
        return performanceCategory;
    }

    @Override
    public String toString() {
        String topperInfo = departmentTopper != null
                ? departmentTopper.getName() + " (" + String.format("%.1f", departmentTopper.getTotalMarks()) + ")"
                : "N/A";
        return String.format(
                "%-22s | %-8d | %-10.2f | %-10.1f | %-10.1f | %-25s | %-18s",
                departmentName, totalStudents, averageMarks, highestMarks, lowestMarks,
                topperInfo, performanceCategory
        );
    }
}
