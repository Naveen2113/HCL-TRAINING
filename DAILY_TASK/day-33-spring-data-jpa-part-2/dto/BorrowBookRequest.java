package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "BorrowBookRequest", description = "Payload for borrowing a book copy")
public record BorrowBookRequest(
        @Schema(description = "Name of the borrower", example = "Asha Menon", maxLength = 120)
        @NotBlank(message = "Borrower name is required")
        @Size(max = 120, message = "Borrower name must not exceed 120 characters")
        String borrowerName
) {}
