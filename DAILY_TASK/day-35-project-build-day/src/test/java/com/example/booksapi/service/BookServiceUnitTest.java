package com.example.booksapi.service;

import com.example.booksapi.dto.BookPatchRequest;
import com.example.booksapi.dto.BookRequest;
import com.example.booksapi.dto.BookResponse;
import com.example.booksapi.exception.DuplicateResourceException;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.repository.AuthorRepository;
import com.example.booksapi.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceUnitTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void create_savesAndReturnsDto() {
        Author author = new Author("R. K. Narayan", "Writer");
        ReflectionTestUtils.setField(author, "id", 1L);
        BookRequest req = new BookRequest("Malgudi Days", "9788185986005", "Fiction", 1943, 1L, 4, null);

        when(bookRepository.findByIsbn("9788185986005")).thenReturn(Optional.empty());
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.saveAndFlush(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            ReflectionTestUtils.setField(b, "id", 10L);
            ReflectionTestUtils.setField(b, "version", 0L);
            return b;
        });

        BookResponse response = bookService.create(req);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("Malgudi Days");
        assertThat(response.authorName()).isEqualTo("R. K. Narayan");
        assertThat(response.totalCopies()).isEqualTo(4);
        assertThat(response.availableCopies()).isEqualTo(4);
    }

    @Test
    void create_throwsDuplicateWhenIsbnExists() {
        Author author = new Author("Jane Austen", "Novelist");
        Book existing = new Book("Pride", "9780141439518", "Romance", 1813, author);
        BookRequest req = new BookRequest("Duplicate", "9780141439518", "Romance", 1813, 1L, 2, null);

        when(bookRepository.findByIsbn("9780141439518")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> bookService.create(req))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("9780141439518");
    }

    @Test
    void replace_throwsOptimisticLockingWhenVersionStale() {
        Author author = new Author("Jane Austen", "Novelist");
        ReflectionTestUtils.setField(author, "id", 1L);
        Book existing = new Book("Pride", "9780141439518", "Romance", 1813, author);
        ReflectionTestUtils.setField(existing, "id", 5L);
        ReflectionTestUtils.setField(existing, "version", 2L);

        when(bookRepository.findDetailedById(5L)).thenReturn(Optional.of(existing));
        BookRequest req = new BookRequest("Pride Updated", "9780141439518", "Romance", 1813, 1L, 3, 1L);

        assertThatThrownBy(() -> bookService.replace(5L, req))
                .isInstanceOf(OptimisticLockingFailureException.class)
                .hasMessageContaining("Stale version");
    }

    @Test
    void patch_throwsWhenEmpty() {
        BookPatchRequest empty = new BookPatchRequest(null, null, null, null, null, null, null);
        assertThatThrownBy(() -> bookService.patch(1L, empty))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one supported field");
    }

    @Test
    void delete_throwsWhenNotFound() {
        when(bookRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> bookService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void findAll_rejectsUnsupportedSortField() {
        PageRequest bad = PageRequest.of(0, 5, Sort.by("nonExistentColumn"));
        assertThatThrownBy(() -> bookService.findAll(bad))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported sort field");
    }

    @Test
    void delete_deletesExistingBook() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        bookService.delete(1L);
        verify(bookRepository).deleteById(1L);
    }
}
