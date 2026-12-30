package com.example.booksapi.service;

import com.example.booksapi.dto.BookPatchRequest;
import com.example.booksapi.dto.BookRequest;
import com.example.booksapi.dto.BookResponse;
import com.example.booksapi.dto.PagedResponse;
import com.example.booksapi.exception.DuplicateResourceException;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.repository.AuthorRepository;
import com.example.booksapi.repository.BookRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class BookService {

    private static final Map<String, String> SORT_FIELD_MAP = Map.of(
            "id", "id",
            "title", "title",
            "isbn", "isbn",
            "genre", "genre",
            "publishedyear", "publishedYear",
            "author", "author.name",
            "authorname", "author.name",
            "createdat", "createdAt",
            "createddate", "createdAt"
    );

    private final BookRepository books;
    private final AuthorRepository authors;

    public BookService(BookRepository books, AuthorRepository authors) {
        this.books = books;
        this.authors = authors;
    }

    public PagedResponse<BookResponse> findAll(Pageable pageable) {
        Pageable sanitized = sanitizePageable(pageable);
        Page<BookResponse> page = books.findAll(sanitized).map(this::toResponse);
        return PagedResponse.from(page);
    }

    public List<BookResponse> search(String title, String author, String isbn) {
        if (isbn != null && !isbn.isBlank()) {
            return books.findByIsbn(isbn.trim()).map(this::toResponse).stream().toList();
        }
        if (title != null && !title.isBlank()) {
            return books.findByTitle(title.trim()).stream().map(this::toResponse).toList();
        }
        if (author != null && !author.isBlank()) {
            return books.findByAuthorContainingIgnoreCase(author.trim()).stream().map(this::toResponse).toList();
        }
        return books.findAllWithAuthor().stream().map(this::toResponse).toList();
    }

    public BookResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Book getEntity(Long id) {
        return books.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
    }

    public List<BookResponse> findByAuthor(Long authorId) {
        if (!authors.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found: " + authorId);
        }
        return books.findByAuthorId(authorId).stream().map(this::toResponse).toList();
    }

    public List<BookResponse> findRecent(int sinceYear) {
        return books.findRecentBooksNative(sinceYear).stream().map(this::toResponse).toList();
    }

    public List<BookResponse> findByGenreSince(String genre, int sinceYear) {
        return books.findByGenreSinceYear(genre, sinceYear).stream().map(this::toResponse).toList();
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        books.findByIsbn(request.isbn()).ifPresent(existing -> {
            throw new DuplicateResourceException("A book with ISBN '" + request.isbn() + "' already exists.");
        });
        Author author = getAuthor(request.authorId());
        Book book = new Book(
                request.title().trim(),
                request.isbn().trim(),
                request.genre().trim(),
                request.publishedYear(),
                author,
                request.totalCopies()
        );
        return toResponse(books.saveAndFlush(book));
    }

    @Transactional
    public BookResponse replace(Long id, BookRequest request) {
        Book book = getEntity(id);
        verifyVersion(book, request.version());
        ensureUniqueIsbn(book, request.isbn());
        book.setTitle(request.title().trim());
        book.setIsbn(request.isbn().trim());
        book.setGenre(request.genre().trim());
        book.setPublishedYear(request.publishedYear());
        book.setAuthor(getAuthor(request.authorId()));
        if (request.totalCopies() != null) {
            updateCopies(book, request.totalCopies());
        }
        return toResponse(books.saveAndFlush(book));
    }

    @Transactional
    public BookResponse patch(Long id, BookPatchRequest request) {
        if (!request.hasAnyField()) {
            throw new IllegalArgumentException("PATCH body must contain at least one supported field");
        }
        Book book = getEntity(id);
        verifyVersion(book, request.version());
        if (request.title() != null) {
            book.setTitle(request.title().trim());
        }
        if (request.isbn() != null) {
            ensureUniqueIsbn(book, request.isbn());
            book.setIsbn(request.isbn().trim());
        }
        if (request.genre() != null) {
            book.setGenre(request.genre().trim());
        }
        if (request.publishedYear() != null) {
            book.setPublishedYear(request.publishedYear());
        }
        if (request.authorId() != null) {
            book.setAuthor(getAuthor(request.authorId()));
        }
        if (request.totalCopies() != null) {
            updateCopies(book, request.totalCopies());
        }
        return toResponse(books.saveAndFlush(book));
    }

    @Transactional
    public void delete(Long id) {
        if (!books.existsById(id)) {
            throw new ResourceNotFoundException("Book not found: " + id);
        }
        books.deleteById(id);
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.getGenre(),
                book.getPublishedYear(),
                book.getAuthor().getId(),
                book.getAuthor().getName(),
                book.getCategory() == null ? null : book.getCategory().getId(),
                book.getCategory() == null ? null : book.getCategory().getName(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getCreatedAt(),
                book.getUpdatedAt(),
                book.getVersion()
        );
    }

    private void verifyVersion(Book book, Long expectedVersion) {
        if (expectedVersion != null && !Objects.equals(book.getVersion(), expectedVersion)) {
            throw new OptimisticLockingFailureException(
                    "Stale version for book " + book.getId()
                            + ": expected=" + expectedVersion + ", actual=" + book.getVersion());
        }
    }

    private void ensureUniqueIsbn(Book current, String newIsbn) {
        if (!current.getIsbn().equals(newIsbn.trim())) {
            books.findByIsbn(newIsbn.trim()).ifPresent(existing -> {
                throw new DuplicateResourceException("A book with ISBN '" + newIsbn + "' already exists.");
            });
        }
    }

    private void updateCopies(Book book, int newTotal) {
        int borrowed = book.getTotalCopies() - book.getAvailableCopies();
        if (newTotal < borrowed) {
            throw new IllegalArgumentException(
                    "Total copies (" + newTotal + ") cannot be less than currently borrowed copies (" + borrowed + ").");
        }
        book.setTotalCopies(newTotal);
        book.setAvailableCopies(newTotal - borrowed);
    }

    private Author getAuthor(Long authorId) {
        return authors.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + authorId));
    }

    private Pageable sanitizePageable(Pageable pageable) {
        int page = Math.max(0, pageable.getPageNumber());
        int size = pageable.getPageSize() <= 0 ? 5 : Math.min(pageable.getPageSize(), 50);
        if (pageable.getSort().isUnsorted()) {
            return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "title"));
        }
        List<Sort.Order> orders = new ArrayList<>();
        for (Sort.Order order : pageable.getSort()) {
            String mapped = SORT_FIELD_MAP.get(order.getProperty().toLowerCase());
            if (mapped == null) {
                throw new IllegalArgumentException("Unsupported sort field: " + order.getProperty());
            }
            orders.add(new Sort.Order(order.getDirection(), mapped));
        }
        return PageRequest.of(page, size, Sort.by(orders));
    }
}
