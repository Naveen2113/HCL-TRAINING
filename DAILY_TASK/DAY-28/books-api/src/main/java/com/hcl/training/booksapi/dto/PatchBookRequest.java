package com.hcl.training.booksapi.dto;

/**
 * Request DTO record for partially updating an existing book.
 * Any null field is left unchanged on the target book.
 */
public record PatchBookRequest(
        String title,
        String author,
        String isbn,
        Double price,
        Integer publishedYear
) {
}
