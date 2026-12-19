package com.example.booksapi.dto;

import com.example.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,
        @NotBlank(message = "Genre is required")
        @Size(max = 60, message = "Genre must not exceed 60 characters")
        String genre,
        @NotNull(message = "Published year is required")
        @Positive(message = "Published year must be positive")
        Integer publishedYear,
        @NotNull(message = "Author ID is required")
        @Positive(message = "Author ID must be positive")
        Long authorId
) {}
