package com.example.assignment10.srp;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction for student persistence operations in the SRP refactored design.
 *
 * <p>Single responsibility: defines how student records are stored and retrieved.
 */
public interface StudentRepository {

    StudentRecord save(StudentRecord student);

    Optional<StudentRecord> findByEmail(String email);

    List<StudentRecord> findAll();
}
