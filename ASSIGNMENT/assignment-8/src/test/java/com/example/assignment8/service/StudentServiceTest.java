package com.example.assignment8.service;

import com.example.assignment8.exception.StudentNotFoundException;
import com.example.assignment8.model.Student;
import com.example.assignment8.repository.StudentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for StudentService covering JUnit 5 assertions,
 * parameterized boundary tests, and Mockito repository mocking.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student(1L, "Alice", 85, "B");
    }

    @AfterEach
    void tearDown() {
        sampleStudent = null;
    }

    // --- JUnit 5 Unit Tests (Arrange, Act, Assert) ---

    @Test
    @DisplayName("Should return true when marks are 50 or above")
    void isPassing_validPassingMarks_returnsTrue() {
        // Arrange
        int marks = 50;

        // Act
        boolean result = studentService.isPassing(marks);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("Should return false when marks are below 50")
    void isPassing_validFailingMarks_returnsFalse() {
        // Arrange
        int marks = 49;

        // Act
        boolean result = studentService.isPassing(marks);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when adding null student")
    void addStudent_nullStudent_throwsException() {
        // Arrange
        Student student = null;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(student));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when student name is null")
    void addStudent_nullName_throwsException() {
        // Arrange
        Student student = new Student(null, 80);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(student));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when student name is blank")
    void addStudent_blankName_throwsException() {
        // Arrange
        Student student = new Student("   ", 80);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(student));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("Should construct StudentNotFoundException with custom message")
    void studentNotFoundException_customMessage_preservesMessage() {
        // Arrange
        String expectedMessage = "Custom student missing message";

        // Act
        StudentNotFoundException exception = new StudentNotFoundException(expectedMessage);

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
    }

    // --- Parameterized Boundary Tests ---

    @ParameterizedTest(name = "Marks {0} should give grade {1}")
    @CsvSource({
            "0, F",
            "49, F",
            "50, C",
            "74, C",
            "75, B",
            "89, B",
            "90, A",
            "100, A"
    })
    @DisplayName("Should calculate expected grade for boundary marks")
    void calculateGrade_boundaryValues_returnsExpectedGrade(int marks, String expectedGrade) {
        // Arrange (provided by @CsvSource)

        // Act
        String actualGrade = studentService.calculateGrade(marks);

        // Assert
        assertEquals(expectedGrade, actualGrade);
    }

    @ParameterizedTest(name = "Invalid marks {0} should throw IllegalArgumentException")
    @CsvSource({
            "-1",
            "101"
    })
    @DisplayName("Should throw IllegalArgumentException for invalid boundary marks")
    void calculateGrade_invalidMarks_throwsException(int invalidMarks) {
        // Arrange (provided by @CsvSource)

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> studentService.calculateGrade(invalidMarks)
        );
        assertTrue(exception.getMessage().contains("Marks must be between 0 and 100"));
    }

    // --- Mockito Repository Interaction Tests ---

    @Test
    @DisplayName("Should trim name, calculate grade, and save student using ArgumentCaptor")
    void addStudent_validStudent_savesWithCalculatedGrade() {
        // Arrange
        Student input = new Student("  Bob  ", 92);
        Student saved = new Student(2L, "Bob", 92, "A");
        when(studentRepository.save(any(Student.class))).thenReturn(saved);
        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);

        // Act
        Student result = studentService.addStudent(input);

        // Assert
        verify(studentRepository, times(1)).save(studentCaptor.capture());
        Student captured = studentCaptor.getValue();
        assertNull(captured.getId());
        assertEquals("Bob", captured.getName());
        assertEquals(92, captured.getMarks());
        assertEquals("A", captured.getGrade());
        assertEquals(2L, result.getId());
        assertEquals("A", result.getGrade());
    }

    @Test
    @DisplayName("Should clear any provided ID before saving a new student")
    void addStudent_withExistingId_clearsIdBeforeSaving() {
        // Arrange
        Student input = new Student(99L, "Diana", 76, "F");
        Student saved = new Student(3L, "Diana", 76, "B");
        when(studentRepository.save(any(Student.class))).thenReturn(saved);
        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);

        // Act
        Student result = studentService.addStudent(input);

        // Assert
        verify(studentRepository, times(1)).save(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals("B", captor.getValue().getGrade());
        assertEquals(3L, result.getId());
    }

    @Test
    @DisplayName("Should return student when found by ID")
    void findStudentById_existingId_returnsStudent() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));

        // Act
        Student found = studentService.findStudentById(1L);

        // Assert
        assertEquals(1L, found.getId());
        assertEquals("Alice", found.getName());
        assertEquals(85, found.getMarks());
        assertEquals("B", found.getGrade());
        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw StudentNotFoundException when student ID does not exist")
    void findStudentById_missingId_throwsNotFoundException() {
        // Arrange
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        StudentNotFoundException exception = assertThrows(
                StudentNotFoundException.class,
                () -> studentService.findStudentById(99L)
        );
        assertEquals("Student not found with id: 99", exception.getMessage());
        verify(studentRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Should return list of all students")
    void getAllStudents_returnsStudentList() {
        // Arrange
        Student second = new Student(2L, "Charlie", 60, "C");
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent, second));

        // Act
        List<Student> students = studentService.getAllStudents();

        // Assert
        assertEquals(2, students.size());
        assertEquals("Alice", students.get(0).getName());
        assertEquals("Charlie", students.get(1).getName());
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update existing student details and recalculate grade")
    void updateStudent_existingId_updatesAndRecalculatesGrade() {
        // Arrange
        Student updates = new Student("  Alice Updated  ", 45);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);

        // Act
        Student updated = studentService.updateStudent(1L, updates);

        // Assert
        verify(studentRepository, times(1)).findById(1L);
        verify(studentRepository, times(1)).save(captor.capture());
        assertEquals("Alice Updated", captor.getValue().getName());
        assertEquals(45, captor.getValue().getMarks());
        assertEquals("F", captor.getValue().getGrade());
        assertEquals("F", updated.getGrade());
    }

    @Test
    @DisplayName("Should throw StudentNotFoundException when updating missing student")
    void updateStudent_missingId_throwsNotFoundException() {
        // Arrange
        Student updates = new Student("Ghost", 70);
        when(studentRepository.findById(404L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(StudentNotFoundException.class, () -> studentService.updateStudent(404L, updates));
        verify(studentRepository, times(1)).findById(404L);
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("Should delete student when ID exists")
    void deleteStudent_existingId_deletesSuccessfully() {
        // Arrange
        when(studentRepository.existsById(1L)).thenReturn(true);

        // Act
        studentService.deleteStudent(1L);

        // Assert
        verify(studentRepository, times(1)).existsById(1L);
        verify(studentRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw StudentNotFoundException when deleting missing student")
    void deleteStudent_missingId_throwsNotFoundException() {
        // Arrange
        when(studentRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(99L));
        verify(studentRepository, times(1)).existsById(99L);
        verify(studentRepository, never()).deleteById(any(Long.class));
    }
}
