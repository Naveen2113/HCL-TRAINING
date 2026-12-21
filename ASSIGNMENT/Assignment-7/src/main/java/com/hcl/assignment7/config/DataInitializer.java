package com.hcl.assignment7.config;

import com.hcl.assignment7.entity.Role;
import com.hcl.assignment7.entity.User;
import com.hcl.assignment7.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds default demo accounts into the in-memory H2 database at startup.
 * Passwords are always encoded with BCrypt before persistence.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUserIfAbsent(
                "admin",
                "admin123",
                "Admin User",
                "admin@hcl.example.com",
                Role.ADMIN
        );
        seedUserIfAbsent(
                "student",
                "student123",
                "Student User",
                "student@hcl.example.com",
                Role.STUDENT
        );
    }

    private void seedUserIfAbsent(String username, String rawPassword, String fullName, String email, Role role) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        User user = new User(
                username,
                passwordEncoder.encode(rawPassword),
                fullName,
                email,
                role,
                true
        );
        userRepository.save(user);
        log.info("Seeded default user '{}' with role {}", username, role);
    }
}
