package com.hcl.studentmanagement.repository;

import com.hcl.studentmanagement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for Student database operations.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Checks whether any student already uses the given email (case-insensitive).
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Checks whether another student (excluding the given ID) uses the given email.
     */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
