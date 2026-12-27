package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "AuthorRequest", description = "Request payload for creating or updating an author")
public record AuthorRequest(
        @Schema(description = "Full name of the author", example = "R. K. Narayan", maxLength = 120)
        @NotBlank(message = "Author name is required")
        @Size(max = 120, message = "Author name must not exceed 120 characters")
        String name,

        @Schema(description = "Short biography of the author", example = "Indian writer known for Malgudi stories.", maxLength = 500, nullable = true)
        @Size(max = 500, message = "Bio must not exceed 500 characters")
        String bio
) {}
