package com.lms.backend.dto.user;

import com.lms.backend.entity.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to partially update selected user fields (PATCH)")
public record PatchUserRequest(
        @Pattern(regexp = ".*\\S.*", message = "User name cannot be blank")
        @Size(min = 2, max = 100, message = "User name must be between 2 and 100 characters")
        String name,

        @Email(message = "Email must be a valid email address")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,

        UserRole role
) {
}
