package com.hcl.assignment7.dto;

import java.time.Instant;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        Instant expiresAt,
        String username,
        String role
) {
}
