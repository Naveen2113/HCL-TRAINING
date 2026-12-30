package com.example.assignment10.srp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Simulated email service implementation that logs email delivery instead of contacting an SMTP server.
 *
 * <p>Reason to change: only when email delivery logic or template formatting changes.
 */
@Service("srpStudentEmailService")
public class ConsoleStudentEmailService implements StudentEmailService {

    private static final Logger logger = LoggerFactory.getLogger(ConsoleStudentEmailService.class);

    @Override
    public void sendWelcomeEmail(StudentRecord student) {
        logger.info("Simulated welcome email sent to {} (marks={})", student.email(), student.marks());
    }
}
