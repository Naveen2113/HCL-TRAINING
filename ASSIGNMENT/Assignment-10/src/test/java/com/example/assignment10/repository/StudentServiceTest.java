package com.example.assignment10.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(studentRepository);
    }

    @Test
    void createStudent_validStudent_savesViaRepository() {
        Student student = new Student("Arun", "arun@example.com", "CSE", 85, "9876543210");
        when(studentRepository.save(student)).thenReturn(
                new Student(1L, "Arun", "arun@example.com", "CSE", 85, "9876543210"));

        Student created = studentService.createStudent(student);

        assertEquals(1L, created.getId());
        verify(studentRepository).save(student);
    }

    @Test
    void createStudent_invalidStudent_throwsWithoutCallingRepository() {
        Student invalid = new Student("", "bad-email", "CSE", 105, null);

        assertThrows(IllegalArgumentException.class, () -> studentService.createStudent(invalid));
        verifyNoInteractions(studentRepository);
    }

    @Test
    void getStudentByIdAndDepartment_delegateToRepository() {
        Student s = new Student(2L, "Priya", "priya@example.com", "IT", 91, "9999999999");
        when(studentRepository.findById(2L)).thenReturn(Optional.of(s));
        when(studentRepository.findByDepartmentIgnoreCase("IT")).thenReturn(List.of(s));

        assertTrue(studentService.getStudentById(2L).isPresent());
        assertEquals(1, studentService.getStudentsByDepartment("IT").size());
        verify(studentRepository).findById(2L);
        verify(studentRepository).findByDepartmentIgnoreCase("IT");
    }

    @Test
    void deleteStudent_delegatesToRepository() {
        studentService.deleteStudent(5L);
        verify(studentRepository).deleteById(5L);
    }
}
