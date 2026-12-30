package com.example.assignment10.srp;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * REFACTORED SRP DESIGN.
 *
 * <p>Single responsibility: coordinates the student registration workflow by delegating
 * validation to {@link StudentValidator}, persistence to {@link StudentRepository},
 * and notification to {@link StudentEmailService}.
 *
 * <p>Compare this with {@link StudentManager}: each dependency now has exactly one
 * responsibility, can evolve independently, and can be mocked easily in unit tests.
 */
@Service("srpStudentService")
public class StudentService {

    private final StudentValidator validator;
    private final StudentRepository repository;
    private final StudentEmailService emailService;

    public StudentService(
            @Qualifier("srpStudentValidator") StudentValidator validator,
            @Qualifier("srpStudentRepository") StudentRepository repository,
            @Qualifier("srpStudentEmailService") StudentEmailService emailService) {
        this.validator = validator;
        this.repository = repository;
        this.emailService = emailService;
    }

    public StudentRecord registerStudent(StudentRecord student) {
        validator.validate(student);
        StudentRecord saved = repository.save(student);
        emailService.sendWelcomeEmail(saved);
        return saved;
    }

    public List<StudentRecord> getAllStudents() {
        return repository.findAll();
    }
}
