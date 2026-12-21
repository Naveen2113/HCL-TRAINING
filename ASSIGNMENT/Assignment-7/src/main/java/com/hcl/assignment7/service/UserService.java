package com.hcl.assignment7.service;

import com.hcl.assignment7.dto.DashboardResponse;
import com.hcl.assignment7.dto.StudentProfileResponse;
import com.hcl.assignment7.entity.User;
import com.hcl.assignment7.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public StudentProfileResponse getStudentProfile(String username) {
        User user = findUser(username);
        return new StudentProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                "Student profile retrieved successfully"
        );
    }

    public DashboardResponse getStudentDashboard(String username) {
        User user = findUser(username);
        return new DashboardResponse(
                "Student Dashboard",
                user.getUsername(),
                user.getRole().name(),
                "Welcome to the Student Dashboard, " + user.getFullName() + "!",
                List.of(
                        "View enrolled courses",
                        "Track assignment deadlines",
                        "Check grades and feedback"
                ),
                Map.of(
                        "accessLevel", "STUDENT_OR_ADMIN",
                        "email", user.getEmail()
                )
        );
    }

    public DashboardResponse getAdminDashboard(String username) {
        User user = findUser(username);
        long totalUsers = userRepository.count();
        return new DashboardResponse(
                "Admin Dashboard",
                user.getUsername(),
                user.getRole().name(),
                "Welcome to the Admin Dashboard, " + user.getFullName() + "!",
                List.of(
                        "Manage student and admin accounts",
                        "Monitor authentication activity",
                        "Configure course and security policies"
                ),
                Map.of(
                        "accessLevel", "ADMIN_ONLY",
                        "totalRegisteredUsers", totalUsers
                )
        );
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
