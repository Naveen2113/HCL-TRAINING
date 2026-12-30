package com.example.booksapi.repository;

import com.example.booksapi.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // --- Day 32 Derived Query Methods ---
    @EntityGraph(attributePaths = {"author", "category"})
    List<Book> findByTitle(String title);

    @EntityGraph(attributePaths = {"author", "category"})
    List<Book> findByAuthor_NameContainingIgnoreCase(String authorName);

    @EntityGraph(attributePaths = {"author", "category"})
    Optional<Book> findByIsbn(String isbn);

    @EntityGraph(attributePaths = {"author", "category"})
    List<Book> findByAuthorId(Long authorId);

    // --- Day 32 & 33 Custom JPQL Queries (with JOIN FETCH to prevent N+1) ---
    @Query("SELECT b FROM Book b JOIN FETCH b.author a LEFT JOIN FETCH b.category WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :author, '%'))")
    List<Book> findByAuthorContainingIgnoreCase(@Param("author") String author);

    @Query("SELECT b FROM Book b JOIN FETCH b.author LEFT JOIN FETCH b.category WHERE LOWER(b.genre) = LOWER(:genre) AND b.publishedYear >= :year ORDER BY b.publishedYear DESC")
    List<Book> findByGenreSinceYear(@Param("genre") String genre, @Param("year") Integer year);

    @Query("SELECT b FROM Book b JOIN FETCH b.author LEFT JOIN FETCH b.category")
    List<Book> findAllWithAuthor();

    // --- Day 32 Custom Native SQL Query ---
    @Query(value = "SELECT * FROM books WHERE published_year >= :year ORDER BY title ASC", nativeQuery = true)
    List<Book> findRecentBooksNative(@Param("year") Integer year);

    // --- Day 33 Pagination & N+1 Fix via @EntityGraph ---
    @Override
    @EntityGraph(attributePaths = {"author", "category"})
    Page<Book> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findDetailedById(@Param("id") Long id);
}
