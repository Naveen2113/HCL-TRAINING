
package com.hcl.assignment;

public class StackTraceDemo {

    public static void main(String[] args) {

        String studentName = "Naveen";

        if (studentName != null) {
            System.out.println("Student Name: " + studentName);
            System.out.println("Name Length: " + studentName.length());
        } else {
            System.out.println("Student name is not available");
        }
    }
}
