package com.hcl.training.booksapi.dto;

/**
 * Request DTO record for creating a new book.
 */
public record CreateBookRequest(
        String title,
        String author,
        String isbn,
        Double price,
        Integer publishedYear
) {
}
