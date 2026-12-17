package com.hcl.training.booksapi.dto;

import java.time.LocalDateTime;

/**
 * Standard error response DTO record for API error handling.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp
) {
}
