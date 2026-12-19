package com.example.booksapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorRequest(
        @NotBlank(message = "Author name is required")
        @Size(max = 120, message = "Author name must not exceed 120 characters")
        String name,
        @Size(max = 500, message = "Bio must not exceed 500 characters")
        String bio
) {}
