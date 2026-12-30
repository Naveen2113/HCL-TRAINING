package com.example.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "AuthorResponse", description = "Author representation returned by the API (never exposes raw JPA entity)")
public record AuthorResponse(
        @Schema(description = "Author identifier", example = "1") Long id,
        @Schema(description = "Full name of the author", example = "R. K. Narayan") String name,
        @Schema(description = "Biography", example = "Indian writer known for Malgudi stories.", nullable = true) String bio,
        @Schema(description = "Creation timestamp") Instant createdAt,
        @Schema(description = "Optimistic locking version", example = "0") Long version
) {}
