package com.example.assignment10.srp;

/**
 * Abstraction for sending student email notifications in the SRP refactored design.
 *
 * <p>Single responsibility: delivers email notifications related to students.
 */
public interface StudentEmailService {

    void sendWelcomeEmail(StudentRecord student);
}
