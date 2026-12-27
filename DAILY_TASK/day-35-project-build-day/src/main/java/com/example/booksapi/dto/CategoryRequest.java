package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "CategoryRequest", description = "Request payload for creating or updating a book category")
public record CategoryRequest(
        @Schema(description = "Unique category name", example = "Classic Fiction", maxLength = 80)
        @NotBlank(message = "Category name is required")
        @Size(max = 80, message = "Category name must not exceed 80 characters")
        String name,

        @Schema(description = "Optional description of the category", example = "Timeless literary works", maxLength = 300, nullable = true)
        @Size(max = 300, message = "Description must not exceed 300 characters")
        String description,

        @Schema(description = "Expected optimistic locking version for updates", example = "0", minimum = "0", nullable = true)
        @Min(value = 0, message = "Version must not be negative")
        Long version
) {}
