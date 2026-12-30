package com.example.assignment9.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.example.assignment9.exception.ServiceOperationException;
import com.example.assignment9.exception.StudentNotFoundException;
import com.example.assignment9.model.Student;
import com.example.assignment9.repository.StudentRepository;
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
import org.slf4j.LoggerFactory;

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
 * Unit tests for StudentService covering business logic, repository mocking,
 * and SLF4J log levels (INFO, WARN, ERROR) without leaking sensitive details.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sampleStudent;
    private Logger serviceLogger;
    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student(1L, "Alice", 85, "B");
        serviceLogger = (Logger) LoggerFactory.getLogger(StudentService.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        serviceLogger.addAppender(logAppender);
    }

    @AfterEach
    void tearDown() {
        serviceLogger.detachAppender(logAppender);
        sampleStudent = null;
    }

    @Test
    @DisplayName("Should return true when marks are 50 or above")
    void isPassing_validPassingMarks_returnsTrue() {
        assertTrue(studentService.isPassing(50));
    }

    @Test
    @DisplayName("Should return false when marks are below 50")
    void isPassing_validFailingMarks_returnsFalse() {
        assertFalse(studentService.isPassing(49));
    }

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
        assertEquals(expectedGrade, studentService.calculateGrade(marks));
    }

    @ParameterizedTest(name = "Invalid marks {0} should throw IllegalArgumentException and log WARN")
    @CsvSource({"-1", "101"})
    @DisplayName("Should throw IllegalArgumentException and log WARN for invalid marks")
    void calculateGrade_invalidMarks_throwsExceptionAndLogsWarn(int invalidMarks) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> studentService.calculateGrade(invalidMarks)
        );
        assertTrue(exception.getMessage().contains("Marks must be between 0 and 100"));
        assertTrue(logAppender.list.stream()
                .anyMatch(event -> event.getLevel() == Level.WARN
                        && event.getFormattedMessage().contains("Invalid marks value")));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException and log WARN for null or blank student")
    void addStudent_invalidPayload_throwsAndLogsWarn() {
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(null));
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(new Student("   ", 80)));

        long warnCount = logAppender.list.stream()
                .filter(event -> event.getLevel() == Level.WARN)
                .count();
        assertEquals(2, warnCount);
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("Should save student, calculate grade, log INFO, and omit student name from INFO log")
    void addStudent_validStudent_savesAndLogsInfoWithoutName() {
        Student input = new Student("  Bob PrivateName  ", 92);
        Student saved = new Student(2L, "Bob PrivateName", 92, "A");
        when(studentRepository.save(any(Student.class))).thenReturn(saved);
        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);

        Student result = studentService.addStudent(input);

        verify(studentRepository, times(1)).save(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals("Bob PrivateName", captor.getValue().getName());
        assertEquals("A", result.getGrade());

        assertTrue(logAppender.list.stream()
                .anyMatch(event -> event.getLevel() == Level.INFO
                        && event.getFormattedMessage().contains("Student created successfully")
                        && event.getFormattedMessage().contains("studentId=2")));
        assertFalse(logAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("Bob PrivateName")));
    }

    @Test
    @DisplayName("Should log ERROR once and throw ServiceOperationException on repository failure")
    void addStudent_repositoryFailure_logsErrorAndThrowsSafeException() {
        Student input = new Student("Charlie", 80);
        when(studentRepository.save(any(Student.class)))
                .thenThrow(new RuntimeException("Simulated DB failure with secret=do-not-expose"));

        ServiceOperationException thrown = assertThrows(
                ServiceOperationException.class,
                () -> studentService.addStudent(input)
        );

        assertEquals("Student operation failed due to an unexpected service error.", thrown.getMessage());
        assertFalse(thrown.getMessage().contains("do-not-expose"));

        long errorCount = logAppender.list.stream()
                .filter(event -> event.getLevel() == Level.ERROR
                        && event.getFormattedMessage().contains("unexpected service error"))
                .count();
        assertEquals(1, errorCount);
    }

    @Test
    @DisplayName("Should return student when found by ID")
    void findStudentById_existingId_returnsStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));

        Student found = studentService.findStudentById(1L);

        assertEquals(1L, found.getId());
        assertEquals("B", found.getGrade());
        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw StudentNotFoundException and log WARN when student ID does not exist")
    void findStudentById_missingId_throwsAndLogsWarn() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.findStudentById(99L));
        assertTrue(logAppender.list.stream()
                .anyMatch(event -> event.getLevel() == Level.WARN
                        && event.getFormattedMessage().contains("studentId=99 not found")));
    }

    @Test
    @DisplayName("Should return list of all students and log INFO")
    void getAllStudents_returnsListAndLogsInfo() {
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));

        List<Student> students = studentService.getAllStudents();

        assertEquals(1, students.size());
        assertTrue(logAppender.list.stream()
                .anyMatch(event -> event.getLevel() == Level.INFO
                        && event.getFormattedMessage().contains("Retrieved 1 student record(s)")));
    }

    @Test
    @DisplayName("Should update student details, recalculate grade, and log INFO")
    void updateStudent_existingId_updatesAndLogsInfo() {
        Student updates = new Student("Alice Updated", 45);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Student updated = studentService.updateStudent(1L, updates);

        assertEquals("F", updated.getGrade());
        assertTrue(logAppender.list.stream()
                .anyMatch(event -> event.getLevel() == Level.INFO
                        && event.getFormattedMessage().contains("Student updated successfully")));
    }

    @Test
    @DisplayName("Should delete student when ID exists and log INFO")
    void deleteStudent_existingId_deletesAndLogsInfo() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);

        verify(studentRepository, times(1)).deleteById(1L);
        assertTrue(logAppender.list.stream()
                .anyMatch(event -> event.getLevel() == Level.INFO
                        && event.getFormattedMessage().contains("Student deleted successfully")));
    }

    @Test
    @DisplayName("Should throw StudentNotFoundException and log WARN when deleting missing student")
    void deleteStudent_missingId_throwsAndLogsWarn() {
        when(studentRepository.existsById(99L)).thenReturn(false);

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(99L));
        verify(studentRepository, never()).deleteById(any(Long.class));
        assertTrue(logAppender.list.stream()
                .anyMatch(event -> event.getLevel() == Level.WARN
                        && event.getFormattedMessage().contains("studentId=99 not found")));
    }

    @Test
    @DisplayName("Should wrap unexpected failure during deleteStudent and log ERROR once")
    void deleteStudent_repositoryFailure_logsErrorOnce() {
        when(studentRepository.existsById(5L)).thenThrow(new RuntimeException("DB outage"));

        assertThrows(ServiceOperationException.class, () -> studentService.deleteStudent(5L));

        long errorCount = logAppender.list.stream()
                .filter(event -> event.getLevel() == Level.ERROR)
                .count();
        assertEquals(1, errorCount);
    }
}
