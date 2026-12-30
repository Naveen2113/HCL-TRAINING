package com.example.booksapi.dto;

import com.example.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Nullable fields are optional: only non-null fields are applied by PATCH. */
@Schema(name = "BookPatchRequest", description = "Request payload for partially updating a book; at least one field must be provided")
public record BookPatchRequest(
        @Schema(description = "Updated book title", example = "Malgudi Days (Collector's Edition)", maxLength = 200, nullable = true)
        @Size(max = 200, message = "Title must not exceed 200 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
        String title,

        @Schema(description = "Updated ISBN-10 or ISBN-13", example = "9788185986005", nullable = true)
        @ValidIsbn
        String isbn,

        @Schema(description = "Updated genre", example = "Classic Fiction", maxLength = 60, nullable = true)
        @Size(max = 60, message = "Genre must not exceed 60 characters")
        @Pattern(regexp = ".*\\S.*", message = "Genre must not be blank")
        String genre,

        @Schema(description = "Updated publication year", example = "1943", minimum = "1", nullable = true)
        @Positive(message = "Published year must be positive")
        Integer publishedYear,

        @Schema(description = "Updated author ID", example = "1", minimum = "1", nullable = true)
        @Positive(message = "Author ID must be positive")
        Long authorId,

        @Schema(description = "Updated total copies", example = "5", minimum = "1", nullable = true)
        @Min(value = 1, message = "Total copies must be at least 1")
        Integer totalCopies,

        @Schema(description = "Expected optimistic locking version", example = "0", minimum = "0", nullable = true)
        @Min(value = 0, message = "Version must not be negative")
        Long version
) {
    public boolean hasAnyField() {
        return title != null || isbn != null || genre != null || publishedYear != null
                || authorId != null || totalCopies != null;
    }
}
