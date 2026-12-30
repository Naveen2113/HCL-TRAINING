package com.example.booksapi.repository;

import com.example.booksapi.model.BorrowRecord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    @EntityGraph(attributePaths = {"book", "user"})
    List<BorrowRecord> findByBookIdOrderByBorrowedAtDesc(Long bookId);

    @EntityGraph(attributePaths = {"book", "user"})
    List<BorrowRecord> findByUserIdOrderByBorrowedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"book", "user"})
    Optional<BorrowRecord> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"book", "user"})
    Optional<BorrowRecord> findByBookIdAndBorrowerNameIgnoreCaseAndStatus(Long bookId, String borrowerName, String status);

    @EntityGraph(attributePaths = {"book", "user"})
    Optional<BorrowRecord> findByBookIdAndUserIdAndStatus(Long bookId, Long userId, String status);
}
