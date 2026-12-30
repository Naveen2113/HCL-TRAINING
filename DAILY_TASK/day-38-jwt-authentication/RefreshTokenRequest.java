package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "RefreshTokenRequest", description = "Opaque refresh token used to rotate tokens and obtain a new access JWT")
public record RefreshTokenRequest(
        @Schema(description = "Valid non-revoked refresh token")
        @NotBlank(message = "Refresh token is required")
        String refreshToken
) {}
