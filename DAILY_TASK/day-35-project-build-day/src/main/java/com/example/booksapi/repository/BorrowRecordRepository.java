package com.example.booksapi.repository;

import com.example.booksapi.model.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByBookIdOrderByBorrowedAtDesc(Long bookId);

    Optional<BorrowRecord> findByBookIdAndBorrowerNameIgnoreCaseAndStatus(Long bookId, String borrowerName, String status);
}
