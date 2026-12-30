package com.example.assignment9.repository;

import com.example.assignment9.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for Student persistence operations.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {
}
