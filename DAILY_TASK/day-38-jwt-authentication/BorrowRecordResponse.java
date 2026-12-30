package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "BorrowRecordResponse", description = "Audit record for a book borrow/return transaction")
public record BorrowRecordResponse(
        @Schema(description = "Borrow record ID", example = "1") Long id,
        @Schema(description = "Book ID", example = "1") Long bookId,
        @Schema(description = "Book title", example = "Malgudi Days") String bookTitle,
        @Schema(description = "Owning user ID (null for legacy records)", example = "2", nullable = true) Long ownerUserId,
        @Schema(description = "Borrower name", example = "Asha Menon") String borrowerName,
        @Schema(description = "Timestamp when borrowed") Instant borrowedAt,
        @Schema(description = "Timestamp when returned", nullable = true) Instant returnedAt,
        @Schema(description = "Borrow status", example = "BORROWED") String status
) {}
