package com.example.booksapi.dto;

import com.example.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(name = "BookRequest", description = "Request payload for creating or replacing a book")
public record BookRequest(
        @Schema(description = "Title of the book", example = "1984", maxLength = 200)
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @Schema(description = "Valid ISBN-10 or ISBN-13 (hyphens and spaces are ignored)", example = "9780451524935")
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,

        @Schema(description = "Genre of the book", example = "Dystopian", maxLength = 60)
        @NotBlank(message = "Genre is required")
        @Size(max = 60, message = "Genre must not exceed 60 characters")
        String genre,

        @Schema(description = "Year the book was originally published", example = "1949", minimum = "1")
        @NotNull(message = "Published year is required")
        @Positive(message = "Published year must be positive")
        Integer publishedYear,

        @Schema(description = "Identifier of an existing author", example = "1", minimum = "1")
        @NotNull(message = "Author ID is required")
        @Positive(message = "Author ID must be positive")
        Long authorId,

        @Schema(description = "Total copies in inventory (defaults to 3 when omitted)", example = "3", minimum = "1", nullable = true)
        @Min(value = 1, message = "Total copies must be at least 1")
        Integer totalCopies,

        @Schema(description = "Expected optimistic locking version for PUT updates", example = "0", minimum = "0", nullable = true)
        @Min(value = 0, message = "Version must not be negative")
        Long version
) {}
