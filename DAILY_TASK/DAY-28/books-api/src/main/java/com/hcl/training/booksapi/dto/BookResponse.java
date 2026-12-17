package com.hcl.training.booksapi.dto;

/**
 * Response DTO record returned by book API endpoints.
 */
public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        Double price,
        Integer publishedYear
) {
}
