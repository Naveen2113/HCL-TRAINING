package com.hcl.assignment7;

import com.hcl.assignment7.entity.Role;
import com.hcl.assignment7.entity.User;
import com.hcl.assignment7.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class Assignment7ApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Application context loads and seeds admin and student users with BCrypt hashes")
    void contextLoadsAndUsersAreSeededWithBcrypt() {
        User admin = userRepository.findByUsername("admin").orElseThrow();
        User student = userRepository.findByUsername("student").orElseThrow();

        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.getPassword()).isNotEqualTo("admin123");
        assertThat(admin.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("admin123", admin.getPassword())).isTrue();

        assertThat(student.getRole()).isEqualTo(Role.STUDENT);
        assertThat(student.getPassword()).isNotEqualTo("student123");
        assertThat(student.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("student123", student.getPassword())).isTrue();
    }
}
