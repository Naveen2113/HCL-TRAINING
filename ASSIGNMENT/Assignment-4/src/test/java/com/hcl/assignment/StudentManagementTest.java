
package com.hcl.assignment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudentManagementTest {

    @Test
    void testStudentCreation() {
        StudentManagement student =
                new StudentManagement(101, "Naveen", 95);

        assertEquals(101, student.getStudentId());
        assertEquals("Naveen", student.getStudentName());
        assertEquals(95, student.getMarks());
    }

    @Test
    void testGradeAPlus() {
        StudentManagement student =
                new StudentManagement(101, "Naveen", 95);

        assertEquals("A+", student.calculateGrade());
    }

    @Test
    void testGradeA() {
        StudentManagement student =
                new StudentManagement(102, "Rahul", 82);

        assertEquals("A", student.calculateGrade());
    }

    @Test
    void testGradeFail() {
        StudentManagement student =
                new StudentManagement(103, "Priya", 35);

        assertEquals("Fail", student.calculateGrade());
    }

    @Test
    void testInvalidMarks() {
        assertThrows(IllegalArgumentException.class,
                () -> new StudentManagement(104, "Arun", 110));
    }

    @Test
    void testEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> new StudentManagement(105, "", 75));
    }
}
