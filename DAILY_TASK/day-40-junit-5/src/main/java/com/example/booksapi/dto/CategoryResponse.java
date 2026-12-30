package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "CategoryResponse", description = "Category representation returned by the API")
public record CategoryResponse(
        @Schema(description = "Category ID", example = "1") Long id,
        @Schema(description = "Category name", example = "Classic Fiction") String name,
        @Schema(description = "Category description", example = "Timeless literary works", nullable = true) String description,
        @Schema(description = "Creation timestamp") Instant createdAt,
        @Schema(description = "Last update timestamp") Instant updatedAt,
        @Schema(description = "Optimistic locking version", example = "0") Long version
) {}
