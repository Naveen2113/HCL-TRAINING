package com.example.assignment10.srp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentValidator validator;

    @Mock
    private StudentRepository repository;

    @Mock
    private StudentEmailService emailService;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(validator, repository, emailService);
    }

    @Test
    void registerStudent_validStudent_validatesSavesAndSendsEmailInOrder() {
        StudentRecord input = new StudentRecord("Priya", "priya@example.com", 92);
        when(repository.save(input)).thenReturn(input);

        StudentRecord result = studentService.registerStudent(input);

        assertEquals(input, result);
        InOrder order = inOrder(validator, repository, emailService);
        order.verify(validator).validate(input);
        order.verify(repository).save(input);
        order.verify(emailService).sendWelcomeEmail(input);
    }

    @Test
    void registerStudent_validationFails_doesNotSaveOrSendEmail() {
        StudentRecord invalid = new StudentRecord("", "bad-email", 120);
        doThrow(new IllegalArgumentException("Invalid student")).when(validator).validate(invalid);

        assertThrows(IllegalArgumentException.class, () -> studentService.registerStudent(invalid));
        verifyNoInteractions(repository, emailService);
    }

    @Test
    void getAllStudents_delegatesToRepository() {
        List<StudentRecord> expected = List.of(new StudentRecord("Arun", "arun@example.com", 85));
        when(repository.findAll()).thenReturn(expected);

        List<StudentRecord> actual = studentService.getAllStudents();

        assertEquals(expected, actual);
        verify(repository).findAll();
    }

    @Test
    void inMemoryRepository_saveAndFindByEmail_normalizesCase() {
        InMemoryStudentRepository realRepo = new InMemoryStudentRepository();
        StudentRecord saved = realRepo.save(new StudentRecord("  Arun  ", "Arun@Example.COM", 88));

        assertEquals("Arun", saved.name());
        assertEquals("Arun@Example.COM", saved.email());
        assertEquals(1, realRepo.findAll().size());
        assertEquals(saved, realRepo.findByEmail("arun@example.com").orElseThrow());
    }
}
