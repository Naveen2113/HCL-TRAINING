package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "BookResponse", description = "Book representation returned by the API (DTO, prevents lazy-loading/JSON recursion issues)")
public record BookResponse(
        @Schema(description = "Book identifier", example = "1") Long id,
        @Schema(description = "Title", example = "Malgudi Days") String title,
        @Schema(description = "ISBN-10 or ISBN-13", example = "9788185986005") String isbn,
        @Schema(description = "Genre", example = "Fiction") String genre,
        @Schema(description = "Publication year", example = "1943") Integer publishedYear,
        @Schema(description = "Author identifier", example = "1") Long authorId,
        @Schema(description = "Author name", example = "R. K. Narayan") String authorName,
        @Schema(description = "Optional category identifier", example = "1", nullable = true) Long categoryId,
        @Schema(description = "Optional category name", example = "Fiction", nullable = true) String categoryName,
        @Schema(description = "Total copies owned", example = "3") Integer totalCopies,
        @Schema(description = "Copies currently available to borrow", example = "3") Integer availableCopies,
        @Schema(description = "Creation timestamp") Instant createdAt,
        @Schema(description = "Last update timestamp") Instant updatedAt,
        @Schema(description = "Optimistic locking version", example = "0") Long version
) {}
