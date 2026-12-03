# Student Record Application

## Project Description
A beginner-friendly, lightweight Java 17 CLI Student Record Manager that manages student records (ID, name, email, and marks) in an `ArrayList` with Maven build support—built to demonstrate Git branching, merging, conflict resolution, and remote collaboration.

## Features
- Add a student record (ID, name, email, and marks with validation)
- Display all stored students
- Search for a student by ID

## Technologies Used
- Java 17
- Apache Maven
- JUnit 5 (for unit testing)
- Git & GitHub

## Prerequisites
- JDK 17 or higher
- Apache Maven 3.8+
- Git

## How to Compile and Run
```bash
mvn clean test
mvn package
java -jar target/student-record-application-1.0.0.jar
```

## Example Application Output
```text
=== Student Record Application ===

1. Add Student
2. Display All Students
3. Search Student by ID
4. Exit
Enter your choice: 1
Enter Student ID: 101
Enter Student Name: Aarav Sharma
Enter Student Email: aarav.sharma@example.com
Enter Marks (0-100): 88
Student added successfully: ID: 101 | Name: Aarav Sharma | Email: aarav.sharma@example.com | Marks: 88
```

## Git Workflow Demonstrated
- **Initial Commit:** `initial commit: student record application`
- **Feature Branch:** `feature/student-email` merged into `main`
- **Merge Conflict & Resolution:** `feature/update-readme` and `feature/update-description` conflicted on `README.md` and were resolved manually (see [GIT-MERGE-CONFLICT-REPORT.md](GIT-MERGE-CONFLICT-REPORT.md))
- **Branches Used:** `main`, `feature/student-email`, `feature/update-readme`, `feature/update-description`
- **Remote Repository:** https://github.com/Naveen2113/HCL-TRAINING
