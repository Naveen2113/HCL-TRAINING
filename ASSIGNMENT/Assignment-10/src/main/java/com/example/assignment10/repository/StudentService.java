package com.example.assignment10.repository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic layer for managing {@link Student} records via {@link StudentRepository}.
 *
 * <p>Contains validation and domain rules only — zero SQL or direct database calls.
 */
@Service("jpaStudentService")
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(@Qualifier("jpaStudentRepository") StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null");
        }
        if (student.getName() == null || student.getName().isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (student.getEmail() == null || student.getEmail().isBlank() || !student.getEmail().contains("@")) {
            throw new IllegalArgumentException("Valid student email is required");
        }
        if (student.getDepartment() == null || student.getDepartment().isBlank()) {
            throw new IllegalArgumentException("Student department must not be blank");
        }
        if (student.getMarks() < 0 || student.getMarks() > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        return studentRepository.save(student);
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmailIgnoreCase(email);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Student> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartmentIgnoreCase(department);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }
}
