package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "LoginRequest", description = "Credentials used to authenticate and obtain JWT tokens")
public record LoginRequest(
        @Schema(description = "Registered username", example = "reader")
        @NotBlank(message = "Username is required")
        String username,

        @Schema(description = "User password", example = "Reader@123")
        @NotBlank(message = "Password is required")
        String password
) {}
