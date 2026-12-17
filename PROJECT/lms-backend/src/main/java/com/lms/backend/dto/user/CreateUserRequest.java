package com.lms.backend.dto.user;

import com.lms.backend.entity.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to create a new user")
public record CreateUserRequest(
        @NotBlank(message = "User name cannot be empty")
        @Size(min = 2, max = 100, message = "User name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email cannot be empty")
        @Email(message = "Email must be a valid email address")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,

        @NotBlank(message = "Password cannot be empty")
        @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        String password,

        @NotNull(message = "User role is required")
        UserRole role
) {
}
