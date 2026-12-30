package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "UserResponse", description = "Safe user representation (never exposes password hash)")
public record UserResponse(
        @Schema(description = "User ID", example = "1") Long id,
        @Schema(description = "Username", example = "asha_reader") String username,
        @Schema(description = "Email address", example = "asha@example.com") String email,
        @Schema(description = "Assigned role", example = "USER") String role,
        @Schema(description = "Whether the account is enabled", example = "true") boolean enabled
) {}
