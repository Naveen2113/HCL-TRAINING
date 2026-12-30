package com.example.assignment9.dto;

import java.time.Instant;

/**
 * Safe API error payload returned to clients without exposing internal stack
 * traces, SQL details, or sensitive data.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String correlationId
) {
}
