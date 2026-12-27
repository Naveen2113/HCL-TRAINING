package com.example.booksapi.service;

import com.example.booksapi.dto.BorrowBookRequest;
import com.example.booksapi.dto.BorrowRecordResponse;
import com.example.booksapi.exception.BookBorrowException;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.BorrowRecord;
import com.example.booksapi.repository.BookRepository;
import com.example.booksapi.repository.BorrowRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Handles transactional book borrowing and returning.
 * Demonstrates @Transactional(propagation = REQUIRED, rollbackFor = BookBorrowException.class):
 * decrementing availableCopies is flushed before enforcing the duplicate-loan rule so that
 * throwing the checked BookBorrowException proves Spring rolls back the entire transaction.
 */
@Service
@Transactional(readOnly = true)
public class BorrowService {

    private final BookRepository books;
    private final BorrowRecordRepository borrowRecords;

    public BorrowService(BookRepository books, BorrowRecordRepository borrowRecords) {
        this.books = books;
        this.borrowRecords = borrowRecords;
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = BookBorrowException.class)
    public BorrowRecordResponse borrowBook(Long bookId, BorrowBookRequest request) throws BookBorrowException {
        Book book = books.findDetailedById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new BookBorrowException("No copies currently available for book: " + book.getTitle());
        }

        String borrower = request.borrowerName().trim();
        // Flush inventory update before duplicate-loan validation so rollback restores availableCopies on error
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        books.saveAndFlush(book);

        if (borrowRecords.findByBookIdAndBorrowerNameIgnoreCaseAndStatus(bookId, borrower, "BORROWED").isPresent()) {
            throw new BookBorrowException(
                    "Borrower '" + borrower + "' already has an active loan for book " + bookId);
        }

        BorrowRecord saved = borrowRecords.saveAndFlush(new BorrowRecord(book, borrower));
        return toResponse(saved);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public BorrowRecordResponse returnBook(Long bookId, BorrowBookRequest request) {
        Book book = books.findDetailedById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));

        String borrower = request.borrowerName().trim();
        BorrowRecord record = borrowRecords
                .findByBookIdAndBorrowerNameIgnoreCaseAndStatus(bookId, borrower, "BORROWED")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active borrow record found for '" + borrower + "' on book " + bookId));

        record.markReturned();
        borrowRecords.saveAndFlush(record);

        int updated = Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1);
        book.setAvailableCopies(updated);
        books.saveAndFlush(book);

        return toResponse(record);
    }

    public List<BorrowRecordResponse> historyForBook(Long bookId) {
        if (!books.existsById(bookId)) {
            throw new ResourceNotFoundException("Book not found: " + bookId);
        }
        return borrowRecords.findByBookIdOrderByBorrowedAtDesc(bookId).stream()
                .map(this::toResponse)
                .toList();
    }

    private BorrowRecordResponse toResponse(BorrowRecord record) {
        return new BorrowRecordResponse(
                record.getId(),
                record.getBook().getId(),
                record.getBook().getTitle(),
                record.getBorrowerName(),
                record.getBorrowedAt(),
                record.getReturnedAt(),
                record.getStatus()
        );
    }
}
