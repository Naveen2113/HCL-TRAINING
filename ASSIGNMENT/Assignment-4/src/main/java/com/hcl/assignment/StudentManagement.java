
package com.hcl.assignment;

public class StudentManagement {

    private int studentId;
    private String studentName;
    private double marks;

    public StudentManagement(int studentId, String studentName, double marks) {

        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive");
        }

        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be empty");
        }

        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }

        this.studentId = studentId;
        this.studentName = studentName;
        this.marks = marks;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public double getMarks() {
        return marks;
    }

    public String calculateGrade() {

        if (marks >= 90) {
            return "A+";
        } else if (marks >= 80) {
            return "A";
        } else if (marks >= 70) {
            return "B";
        } else if (marks >= 60) {
            return "C";
        } else if (marks >= 50) {
            return "D";
        } else {
            return "Fail";
        }
    }

    public void displayStudentDetails() {
        System.out.println("Student ID: " + studentId);
        System.out.println("Student Name: " + studentName);
        System.out.println("Marks: " + marks);
        System.out.println("Grade: " + calculateGrade());
        System.out.println("-------------------------");
    }

    public static void main(String[] args) {

        StudentManagement student1 =
                new StudentManagement(101, "Naveen", 95);

        StudentManagement student2 =
                new StudentManagement(102, "Rahul", 82);

        StudentManagement student3 =
                new StudentManagement(103, "Priya", 68);

        student1.displayStudentDetails();
        student2.displayStudentDetails();
        student3.displayStudentDetails();
    }
}
