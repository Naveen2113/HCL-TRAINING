package com.example.assignment10.builder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentBuilderTest {

    @Test
    void build_withRequiredFieldsOnly_createsStudent() {
        Student student = StudentBuilder.builder()
                .name("Arun")
                .email("arun@example.com")
                .department("Computer Science")
                .marks(85)
                .build();

        assertNull(student.getId());
        assertEquals("Arun", student.getName());
        assertEquals("arun@example.com", student.getEmail());
        assertEquals("Computer Science", student.getDepartment());
        assertEquals(85, student.getMarks());
        assertNull(student.getPhoneNumber());
    }

    @Test
    void build_withAllFields_trimsValuesAndSetsOptionalFields() {
        Student student = StudentBuilder.builder()
                .id(10L)
                .name("  Priya  ")
                .email("  priya@example.com  ")
                .department("  Information Technology  ")
                .marks(94)
                .phoneNumber("  9876543210  ")
                .build();

        assertEquals(10L, student.getId());
        assertEquals("Priya", student.getName());
        assertEquals("priya@example.com", student.getEmail());
        assertEquals("Information Technology", student.getDepartment());
        assertEquals(94, student.getMarks());
        assertEquals("9876543210", student.getPhoneNumber());
    }

    @Test
    void build_missingRequiredFields_throwsIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> StudentBuilder.builder()
                .email("arun@example.com")
                .department("CSE")
                .build());

        assertThrows(IllegalStateException.class, () -> StudentBuilder.builder()
                .name("Arun")
                .email("invalid-email")
                .department("CSE")
                .build());

        assertThrows(IllegalStateException.class, () -> StudentBuilder.builder()
                .name("Arun")
                .email("arun@example.com")
                .build());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101, 200})
    void build_marksOutOfRange_throwsIllegalStateException(int marks) {
        assertThrows(IllegalStateException.class, () -> StudentBuilder.builder()
                .name("Arun")
                .email("arun@example.com")
                .department("CSE")
                .marks(marks)
                .build());
    }
}
