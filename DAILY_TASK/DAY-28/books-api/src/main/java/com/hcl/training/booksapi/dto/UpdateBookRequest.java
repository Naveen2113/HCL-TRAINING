package com.hcl.training.booksapi.dto;

/**
 * Request DTO record for fully updating an existing book.
 */
public record UpdateBookRequest(
        String title,
        String author,
        String isbn,
        Double price,
        Integer publishedYear
) {
}
