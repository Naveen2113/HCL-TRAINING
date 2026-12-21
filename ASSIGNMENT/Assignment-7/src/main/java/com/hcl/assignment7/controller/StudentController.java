package com.hcl.assignment7.controller;

import com.hcl.assignment7.dto.DashboardResponse;
import com.hcl.assignment7.dto.StudentProfileResponse;
import com.hcl.assignment7.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final UserService userService;

    public StudentController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<StudentProfileResponse> profile(Authentication authentication) {
        return ResponseEntity.ok(userService.getStudentProfile(authentication.getName()));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> dashboard(Authentication authentication) {
        return ResponseEntity.ok(userService.getStudentDashboard(authentication.getName()));
    }
}
