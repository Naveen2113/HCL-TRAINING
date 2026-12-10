# Student Performance Analytics and Management System

## 1. Project Title
**Student Performance Analytics and Management System** (Modern Java Console Application)

## 2. Assessment Details
- **Program:** HCL Training Program
- **Assessment:** Assessment 2 – Question 1
- **Language & Version:** Java 21 (compatible with Java 17+)
- **Topic:** Modern Java Features (Streams, Lambdas, Optional, Immutable Collections, and CompletableFuture)

## 3. Project Overview
The Student Performance Analytics and Management System is a console-based Java application designed to manage student academic records and compute real-time performance analytics. It processes an immutable dataset of student records across multiple engineering departments and produces tabular reports, rankings, filtered views, optional lookup demonstrations, and an asynchronous department-wise performance summary.

## 4. Problem Statement
Educational institutions often need to analyze student marks across multiple subjects and departments to identify high performers, calculate department averages, rank students, and safely handle missing student records. Traditional imperative loops can make such data-processing pipelines verbose and error-prone. This project solves these requirements cleanly using Modern Java functional programming and asynchronous APIs.

## 5. Objectives
- Model student data using proper object-oriented encapsulation.
- Store initial student records in an immutable collection (`List.of()`).
- Filter, sort, group, and aggregate student records using Java Streams, Lambdas, and Method References.
- Safely handle missing student records using `Optional`, `orElse()`, and `orElseGet()`.
- Generate department-wise performance reports asynchronously using `CompletableFuture.supplyAsync()`.

## 6. Technologies Used
- **Java SE Development Kit (JDK):** Java 21 (LTS)
- **Standard Libraries:**
  - `java.util.*` (`List`, `Map`, `Optional`, `OptionalDouble`, `Comparator`, `DoubleSummaryStatistics`)
  - `java.util.function.Predicate`
  - `java.util.stream.Collectors`
  - `java.util.concurrent.CompletableFuture`
- **Build & Execution:** `javac` and `java` via Windows Command Prompt / PowerShell

## 7. Java Features Implemented
- **Encapsulation & Validation:** Private `final` fields, constructor validation, getters, and computed properties in `Student` and `PerformanceReport`.
- **Immutable Collections:** `List.of()` for student records and `Collections.unmodifiableList` for grouped department lists.
- **Stream API:** `filter()`, `map()`, `mapToDouble()`, `sorted()`, `max()`, `findFirst()`, and `average()`.
- **Functional Interfaces & Lambdas:** `Predicate<Student>` for filtering students above 75%.
- **Method References:** `Student::getTotalMarks`, `Student::getDepartment`, `Student::getPercentage`, `System.out::println`, etc.
- **Collectors:** `Collectors.groupingBy()`, `Collectors.summarizingDouble()`, and `Collectors.collectingAndThen()`.
- **Optional Handling:** `Optional<Student>` and `OptionalDouble` with `ifPresentOrElse()`, `orElse()`, and `orElseGet()`.
- **Asynchronous Programming:** `CompletableFuture.supplyAsync()`, `exceptionally()`, and `join()` for department-wise report generation.

## 8. Project Folder Structure
```text
Question-2/
├── src/
│   ├── Student.java
│   ├── PerformanceReport.java
│   ├── StudentAnalytics.java
│   └── StudentManagementSystem.java
├── output/
│   └── README.md
└── README.md
```

## 9. Explanation of Each Java Class
- **`Student.java`**: Models a student with `studentId`, `name`, `department`, `semester`, and marks in three subjects (`subject1Marks`, `subject2Marks`, `subject3Marks`). Provides constructor validation, getters, `getTotalMarks()`, `getAverageMarks()`, `getPercentage()`, and `toString()`.
- **`PerformanceReport.java`**: Represents the aggregated analytics for a single department, including `departmentName`, `totalStudents`, `averageMarks`, `highestMarks`, `lowestMarks`, `departmentTopper`, and `performanceCategory`.
- **`StudentAnalytics.java`**: Encapsulates all Stream-based analytics and asynchronous operations: filtering with `Predicate`, overall average calculation (`OptionalDouble`), topper identification (`Comparator`), department grouping (`Collectors.groupingBy`), descending ranking, `Optional` ID lookup, and asynchronous report generation (`CompletableFuture`).
- **`StudentManagementSystem.java`**: Contains the `main` method that loads 12 immutable student records and executes all 11 workflow steps in sequence with formatted console tables.

## 10. Functionalities Implemented
1. Load 12 realistic student records across 5 departments (`Computer Science`, `Information Technology`, `Electronics`, `Mechanical`, `Civil`).
2. Display all student records in a formatted table (ID, Name, Department, Semester, Subject 1–3, Total, Average, Percentage).
3. Filter and display students scoring above 75% using `Predicate<Student>` and Streams.
4. Calculate overall average total marks and overall average percentage using `mapToDouble()` and `OptionalDouble`.
5. Identify and display the overall topper using `Stream.max()` and `Comparator.comparingDouble()`.
6. Group and display students by department using `Collectors.groupingBy()`.
7. Sort and display students in descending order of total marks.
8. Demonstrate `Optional` search for both an existing student (`STU104`) and a missing student (`STU999`) using `orElse()` and `orElseGet()`.
9. Generate and display a department-wise performance report asynchronously using `CompletableFuture.supplyAsync()` and `join()`.

## 11. Sample Execution Output
```text
======================================================================================================================
  STUDENT PERFORMANCE ANALYTICS AND MANAGEMENT SYSTEM
======================================================================================================================
Loaded 12 immutable student records successfully.

----------------------------------------------------------------------------------------------------------------------
  3. OVERALL AVERAGE PERFORMANCE
----------------------------------------------------------------------------------------------------------------------
Overall Average Total Marks : 230.29 / 300.00
Overall Average Percentage  : 76.76%

----------------------------------------------------------------------------------------------------------------------
  4. OVERALL TOPPER
----------------------------------------------------------------------------------------------------------------------
Topper Details:
  Student[ID=STU102, Name=Priya Nair, Dept=Computer Science, Sem=6, Marks=(94.0, 89.0, 92.5), Total=275.5, Avg=91.83, Pct=91.83%]

----------------------------------------------------------------------------------------------------------------------
  8. ASYNCHRONOUS DEPARTMENT-WISE PERFORMANCE REPORT
----------------------------------------------------------------------------------------------------------------------
Starting asynchronous department-wise performance report generation...
Main thread is waiting for the asynchronous report to complete...

Department             | Students | Avg Marks  | Highest    | Lowest     | Department Topper         | Category
----------------------------------------------------------------------------------------------------------------------
Computer Science       | 3        | 259.50     | 275.5      | 238.5      | Priya Nair (275.5)        | Excellent
Information Technology | 3        | 233.17     | 257.5      | 211.5      | Sneha Iyer (257.5)        | Good
Electronics            | 2        | 229.50     | 243.5      | 215.5      | Ananya Gupta (243.5)      | Good
Mechanical             | 2        | 215.00     | 232.5      | 197.5      | Meera Krishnan (232.5)    | Good
Civil                  | 2        | 198.25     | 214.0      | 182.5      | Divya Menon (214.0)       | Average
```

## 12. Compilation Instructions
Open Windows Command Prompt inside `Question-2` and run:
```cmd
cd src
javac *.java
```

## 13. Execution Instructions
From the `Question-2\src` directory, run:
```cmd
java StudentManagementSystem
```

## 14. Expected Results
- The program compiles with zero errors or warnings.
- All 12 student records are displayed in an aligned table.
- 7 students scoring above 75% are filtered and displayed.
- Overall average total marks (`230.29 / 300.00`) and percentage (`76.76%`) are computed dynamically.
- Overall topper (`Priya Nair`, `275.5`) is identified.
- Students are grouped across all 5 departments and ranked 1 to 12.
- `Optional` search handles both found (`STU104`) and missing (`STU999`) IDs gracefully.
- The asynchronous department-wise report completes and prints all 5 department summaries before the application exits.

## 15. Conclusion
This project demonstrates how Modern Java features—such as immutable collections, Stream pipelines, functional predicates, `Optional`, and `CompletableFuture`—work together to build clean, maintainable, and responsive data analytics applications.
