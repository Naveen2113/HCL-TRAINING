package com.example.assignment10.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    @Qualifier("jpaStudentRepository")
    private StudentRepository studentRepository;

    @Test
    void saveAndFindByEmailIgnoreCase_persistsAndRetrievesStudent() {
        Student student = new Student("Arun", "arun@example.com", "Computer Science", 85, "9876543210");
        Student saved = studentRepository.save(student);

        assertNotNull(saved.getId());
        Optional<Student> found = studentRepository.findByEmailIgnoreCase("ARUN@EXAMPLE.COM");
        assertTrue(found.isPresent());
        assertEquals("Arun", found.get().getName());
    }

    @Test
    void findByDepartmentIgnoreCase_returnsMatchingStudentsOnly() {
        studentRepository.save(new Student("Arun", "arun@example.com", "Computer Science", 85, "111"));
        studentRepository.save(new Student("Priya", "priya@example.com", "computer science", 92, "222"));
        studentRepository.save(new Student("Karthik", "karthik@example.com", "Mechanical", 78, "333"));

        List<Student> csStudents = studentRepository.findByDepartmentIgnoreCase("Computer Science");

        assertEquals(2, csStudents.size());
    }

    @Test
    void deleteById_removesStudent() {
        Student saved = studentRepository.save(
                new Student("Divya", "divya@example.com", "ECE", 88, "444"));

        studentRepository.deleteById(saved.getId());

        assertFalse(studentRepository.findById(saved.getId()).isPresent());
    }
}
