package com.example.booksapi.service;

import com.example.booksapi.dto.BorrowBookRequest;
import com.example.booksapi.dto.BorrowRecordResponse;
import com.example.booksapi.exception.BookBorrowException;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.BorrowRecord;
import com.example.booksapi.model.Role;
import com.example.booksapi.model.User;
import com.example.booksapi.repository.BookRepository;
import com.example.booksapi.repository.BorrowRecordRepository;
import com.example.booksapi.repository.UserRepository;
import com.example.booksapi.security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class BorrowService {

    private final BookRepository books;
    private final BorrowRecordRepository borrowRecords;
    private final UserRepository users;

    public BorrowService(BookRepository books, BorrowRecordRepository borrowRecords, UserRepository users) {
        this.books = books;
        this.borrowRecords = borrowRecords;
        this.users = users;
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = BookBorrowException.class)
    public BorrowRecordResponse borrowBook(Long bookId, BorrowBookRequest request) throws BookBorrowException {
        return borrowBook(bookId, request, null);
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = BookBorrowException.class)
    public BorrowRecordResponse borrowBook(Long bookId,
                                           BorrowBookRequest request,
                                           CustomUserDetails principal) throws BookBorrowException {
        Book book = books.findDetailedById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new BookBorrowException("No copies currently available for book: " + book.getTitle());
        }

        String borrower = request.borrowerName().trim();
        User owner = null;
        if (principal != null) {
            owner = users.findById(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getId()));
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        books.saveAndFlush(book);

        if (owner != null) {
            if (borrowRecords.findByBookIdAndUserIdAndStatus(bookId, owner.getId(), "BORROWED").isPresent()) {
                throw new BookBorrowException(
                        "User '" + owner.getUsername() + "' already has an active loan for book " + bookId);
            }
        } else if (borrowRecords.findByBookIdAndBorrowerNameIgnoreCaseAndStatus(bookId, borrower, "BORROWED").isPresent()) {
            throw new BookBorrowException(
                    "Borrower '" + borrower + "' already has an active loan for book " + bookId);
        }

        BorrowRecord saved = borrowRecords.saveAndFlush(new BorrowRecord(book, owner, borrower));
        return toResponse(saved);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public BorrowRecordResponse returnBook(Long bookId, BorrowBookRequest request) {
        return returnBook(bookId, request, null);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public BorrowRecordResponse returnBook(Long bookId,
                                           BorrowBookRequest request,
                                           CustomUserDetails principal) {
        Book book = books.findDetailedById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));

        String borrower = request.borrowerName().trim();
        BorrowRecord record = resolveActiveBorrowRecord(bookId, borrower, principal);

        if (principal != null) {
            verifyOwnershipOrAdmin(record, principal);
        }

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

    public List<BorrowRecordResponse> findForUser(Long userId) {
        return borrowRecords.findByUserIdOrderByBorrowedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public BorrowRecordResponse findByIdWithOwnershipCheck(Long borrowId, CustomUserDetails principal) {
        BorrowRecord record = borrowRecords.findDetailedById(borrowId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found: " + borrowId));
        verifyOwnershipOrAdmin(record, principal);
        return toResponse(record);
    }

    private BorrowRecord resolveActiveBorrowRecord(Long bookId, String borrower, CustomUserDetails principal) {
        if (principal != null && principal.getRole() != Role.ADMIN) {
            return borrowRecords.findByBookIdAndUserIdAndStatus(bookId, principal.getId(), "BORROWED")
                    .or(() -> borrowRecords.findByBookIdAndBorrowerNameIgnoreCaseAndStatus(bookId, borrower, "BORROWED"))
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No active borrow record found for '" + borrower + "' on book " + bookId));
        }
        return borrowRecords.findByBookIdAndBorrowerNameIgnoreCaseAndStatus(bookId, borrower, "BORROWED")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active borrow record found for '" + borrower + "' on book " + bookId));
    }

    private void verifyOwnershipOrAdmin(BorrowRecord record, CustomUserDetails principal) {
        if (principal.getRole() == Role.ADMIN) {
            return;
        }
        Long ownerId = record.getUser() == null ? null : record.getUser().getId();
        if (ownerId == null || !Objects.equals(ownerId, principal.getId())) {
            throw new AccessDeniedException("You do not have permission to access another user's borrow record.");
        }
    }

    private BorrowRecordResponse toResponse(BorrowRecord record) {
        Long ownerId = record.getUser() == null ? null : record.getUser().getId();
        return new BorrowRecordResponse(
                record.getId(),
                record.getBook().getId(),
                record.getBook().getTitle(),
                ownerId,
                record.getBorrowerName(),
                record.getBorrowedAt(),
                record.getReturnedAt(),
                record.getStatus()
        );
    }
}
