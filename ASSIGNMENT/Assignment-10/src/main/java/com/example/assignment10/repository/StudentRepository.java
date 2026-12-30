package com.example.assignment10.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for {@link Student}.
 *
 * <p>Demonstrates the Repository Design Pattern: isolates all database access logic
 * behind a clean collection-like interface so {@link StudentService} contains no SQL
 * or JPA queries.
 */
@Repository("jpaStudentRepository")
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmailIgnoreCase(String email);

    List<Student> findByDepartmentIgnoreCase(String department);
}
