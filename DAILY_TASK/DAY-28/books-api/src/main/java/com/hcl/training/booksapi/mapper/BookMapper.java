package com.hcl.training.booksapi.mapper;

import com.hcl.training.booksapi.dto.BookResponse;
import com.hcl.training.booksapi.dto.CreateBookRequest;
import com.hcl.training.booksapi.dto.PatchBookRequest;
import com.hcl.training.booksapi.dto.UpdateBookRequest;
import com.hcl.training.booksapi.entity.Book;
import org.springframework.stereotype.Component;

/**
 * Mapping layer converting between Book entities and DTO records.
 */
@Component
public class BookMapper {

    public Book toEntity(CreateBookRequest request) {
        return new Book(
                null,
                request.title(),
                request.author(),
                request.isbn(),
                request.price(),
                request.publishedYear()
        );
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPrice(),
                book.getPublishedYear()
        );
    }

    public void updateEntity(Book book, UpdateBookRequest request) {
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());
        book.setPrice(request.price());
        book.setPublishedYear(request.publishedYear());
    }

    public void patchEntity(Book book, PatchBookRequest request) {
        if (request.title() != null) {
            book.setTitle(request.title());
        }
        if (request.author() != null) {
            book.setAuthor(request.author());
        }
        if (request.isbn() != null) {
            book.setIsbn(request.isbn());
        }
        if (request.price() != null) {
            book.setPrice(request.price());
        }
        if (request.publishedYear() != null) {
            book.setPublishedYear(request.publishedYear());
        }
    }
}
