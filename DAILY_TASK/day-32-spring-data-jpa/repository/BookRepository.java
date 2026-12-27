package com.example.booksapi.repository;

import com.example.booksapi.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Day 32 stage snapshot demonstrating derived query methods, JPQL @Query, and native SQL @Query.
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    // Derived query methods
    List<Book> findByTitle(String title);

    List<Book> findByAuthorNameContainingIgnoreCase(String author);

    Optional<Book> findByIsbn(String isbn);

    // Custom JPQL query
    @Query("SELECT b FROM Book b WHERE LOWER(b.genre) = LOWER(:genre) AND b.publishedYear >= :year ORDER BY b.publishedYear DESC")
    List<Book> findByGenreSinceYear(@Param("genre") String genre, @Param("year") Integer year);

    // Custom native SQL query
    @Query(value = "SELECT * FROM books WHERE published_year >= :year ORDER BY title ASC", nativeQuery = true)
    List<Book> findRecentBooksNative(@Param("year") Integer year);
}
