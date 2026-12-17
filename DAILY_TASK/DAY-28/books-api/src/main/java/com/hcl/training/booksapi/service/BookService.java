package com.hcl.training.booksapi.service;

import com.hcl.training.booksapi.dto.BookResponse;
import com.hcl.training.booksapi.dto.CreateBookRequest;
import com.hcl.training.booksapi.dto.PatchBookRequest;
import com.hcl.training.booksapi.dto.UpdateBookRequest;
import com.hcl.training.booksapi.entity.Book;
import com.hcl.training.booksapi.exception.BookNotFoundException;
import com.hcl.training.booksapi.mapper.BookMapper;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service layer managing books in an in-memory map.
 */
@Service
public class BookService {

    private final Map<Long, Book> bookStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);
    private final BookMapper bookMapper;

    public BookService(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
        seedSampleBooks();
    }

    private void seedSampleBooks() {
        createBook(new CreateBookRequest("Effective Java", "Joshua Bloch", "978-0134685991", 45.99, 2018));
        createBook(new CreateBookRequest("Clean Code", "Robert C. Martin", "978-0132350884", 39.99, 2008));
        createBook(new CreateBookRequest("Spring in Action", "Craig Walls", "978-1617297571", 49.99, 2022));
    }

    public BookResponse createBook(CreateBookRequest request) {
        validateRequiredFields(request.title(), request.author(), request.price());
        Book book = bookMapper.toEntity(request);
        long id = idGenerator.incrementAndGet();
        book.setId(id);
        bookStore.put(id, book);
        return bookMapper.toResponse(book);
    }

    public List<BookResponse> getAllBooks() {
        return bookStore.values().stream()
                .sorted(Comparator.comparing(Book::getId))
                .map(bookMapper::toResponse)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        return bookMapper.toResponse(findBookOrThrow(id));
    }

    public BookResponse updateBook(Long id, UpdateBookRequest request) {
        validateRequiredFields(request.title(), request.author(), request.price());
        Book existing = findBookOrThrow(id);
        bookMapper.updateEntity(existing, request);
        return bookMapper.toResponse(existing);
    }

    public BookResponse patchBook(Long id, PatchBookRequest request) {
        if (request.title() != null && request.title().isBlank()) {
            throw new IllegalArgumentException("Book title cannot be blank");
        }
        if (request.author() != null && request.author().isBlank()) {
            throw new IllegalArgumentException("Book author cannot be blank");
        }
        if (request.price() != null && request.price() < 0) {
            throw new IllegalArgumentException("Book price cannot be negative");
        }
        Book existing = findBookOrThrow(id);
        bookMapper.patchEntity(existing, request);
        return bookMapper.toResponse(existing);
    }

    public void deleteBook(Long id) {
        Book removed = bookStore.remove(id);
        if (removed == null) {
            throw new BookNotFoundException(id);
        }
    }

    public List<BookResponse> searchByTitle(String title) {
        String query = title == null ? "" : title.trim().toLowerCase(Locale.ROOT);
        return bookStore.values().stream()
                .filter(book -> query.isEmpty()
                        || (book.getTitle() != null && book.getTitle().toLowerCase(Locale.ROOT).contains(query)))
                .sorted(Comparator.comparing(Book::getId))
                .map(bookMapper::toResponse)
                .toList();
    }

    private Book findBookOrThrow(Long id) {
        Book book = bookStore.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    private void validateRequiredFields(String title, String author, Double price) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Book title is required");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Book author is required");
        }
        if (price != null && price < 0) {
            throw new IllegalArgumentException("Book price cannot be negative");
        }
    }
}
