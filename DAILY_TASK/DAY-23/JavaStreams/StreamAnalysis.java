
import java.util.*;
import java.util.stream.*;

class StreamAnalysis {

    static class Employee {
        int id;
        String name;
        String department;
        double salary;

        Employee(int id, String name, String department, double salary) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.salary = salary;
        }

        public String toString() {
            return id + " | " + name + " | " +
                   department + " | " + salary;
        }
    }

    public static void main(String[] args) {

        List<Employee> employees = Arrays.asList(
            new Employee(101, "Arun", "IT", 60000),
            new Employee(102, "Kumar", "HR", 45000),
            new Employee(103, "Priya", "IT", 75000),
            new Employee(104, "Divya", "Finance", 55000),
            new Employee(105, "Ravi", "HR", 40000),
            new Employee(106, "Meena", "IT", 80000)
        );

        System.out.println("EMPLOYEE DETAILS");
        employees.forEach(System.out::println);

        // Pipeline 1: Filter employees earning above 50000
System.out.println("\nEMPLOYEES WITH SALARY ABOVE 50000");

List<Employee> highSalaryEmployees = employees.stream()
        .filter(e -> e.salary > 50000)
        .collect(Collectors.toList());

highSalaryEmployees.forEach(System.out::println);

        // Pipeline 2: Calculate average salary department-wise
System.out.println("\nAVERAGE SALARY BY DEPARTMENT");

Map<String, Double> averageSalary = employees.stream()
        .collect(Collectors.groupingBy(
                e -> e.department,
                Collectors.averagingDouble(e -> e.salary)
        ));

averageSalary.forEach((department, average) ->
        System.out.println(department + " : " + average)
);

// Pipeline 3: Find top 3 highest-paid employees
System.out.println("\nTOP 3 HIGHEST-PAID EMPLOYEES");

List<Employee> topThreeEmployees = employees.stream()
        .sorted(Comparator.comparingDouble(
                (Employee e) -> e.salary
        ).reversed())
        .limit(3)
        .collect(Collectors.toList());

topThreeEmployees.forEach(System.out::println);

    }
}
