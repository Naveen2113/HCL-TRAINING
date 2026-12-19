package com.example.booksapi.dto;

import com.example.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Nullable fields are optional: only non-null fields are applied by PATCH. */
public record BookPatchRequest(
        @Size(max = 200, message = "Title must not exceed 200 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
        String title,
        @ValidIsbn
        String isbn,
        @Size(max = 60, message = "Genre must not exceed 60 characters")
        @Pattern(regexp = ".*\\S.*", message = "Genre must not be blank")
        String genre,
        @Positive(message = "Published year must be positive")
        Integer publishedYear,
        @Positive(message = "Author ID must be positive")
        Long authorId
) {
    public boolean hasAnyField() {
        return title != null || isbn != null || genre != null || publishedYear != null || authorId != null;
    }
}
