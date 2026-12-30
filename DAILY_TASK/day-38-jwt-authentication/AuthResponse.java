package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "AuthResponse", description = "JWT authentication response containing short-lived access token and rotatable refresh token")
public record AuthResponse(
        @Schema(description = "Token type", example = "Bearer") String tokenType,
        @Schema(description = "Signed JWT access token (expires in 5 minutes)") String accessToken,
        @Schema(description = "Access token lifetime in seconds", example = "300") long expiresIn,
        @Schema(description = "Opaque refresh token (rotated on every refresh)") String refreshToken,
        @Schema(description = "Authenticated username", example = "reader") String username,
        @Schema(description = "Granted authorities", example = "[\"ROLE_USER\"]") List<String> roles
) {}
