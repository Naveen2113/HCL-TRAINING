package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LogoutRequest", description = "Optional refresh token to revoke alongside the current access token")
public record LogoutRequest(
        @Schema(description = "Refresh token to revoke (optional when revoking only the current access token)", nullable = true)
        String refreshToken
) {}
