package com.example.assignment8.repository;

import com.example.assignment8.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for Student persistence operations.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {
}
