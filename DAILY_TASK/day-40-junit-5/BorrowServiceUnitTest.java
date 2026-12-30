package com.example.booksapi.service;

import com.example.booksapi.dto.BorrowRecordResponse;
import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.BorrowRecord;
import com.example.booksapi.model.Role;
import com.example.booksapi.model.User;
import com.example.booksapi.repository.BookRepository;
import com.example.booksapi.repository.BorrowRecordRepository;
import com.example.booksapi.repository.UserRepository;
import com.example.booksapi.security.CustomUserDetails;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("BorrowService — IDOR Ownership Unit Tests")
class BorrowServiceUnitTest {

    @Mock private BookRepository bookRepository;
    @Mock private BorrowRecordRepository borrowRecordRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private BorrowService borrowService;

    private BorrowRecord createOwnedRecord(Long recordId, User owner) {
        Author author = new Author("George Orwell", "Novelist");
        Book book = new Book("1984", "9780451524935", "Dystopian", 1949, author, 2);
        ReflectionTestUtils.setField(book, "id", 10L);
        BorrowRecord record = new BorrowRecord(book, owner, owner.getUsername());
        ReflectionTestUtils.setField(record, "id", recordId);
        return record;
    }

    @Test
    @DisplayName("Owner USER can view their own borrow record")
    void findByIdWithOwnershipCheck_ownerAllowed() {
        User alice = new User("alice", "alice@example.com", "hash", Role.USER);
        ReflectionTestUtils.setField(alice, "id", 1L);
        BorrowRecord record = createOwnedRecord(99L, alice);
        when(borrowRecordRepository.findDetailedById(99L)).thenReturn(Optional.of(record));

        BorrowRecordResponse response = borrowService.findByIdWithOwnershipCheck(99L, new CustomUserDetails(alice));
        assertEquals(1L, response.ownerUserId());
        assertEquals(99L, response.id());
    }

    @Test
    @DisplayName("Different USER is denied access to another user's borrow record (IDOR prevention)")
    void findByIdWithOwnershipCheck_otherUserForbidden() {
        User alice = new User("alice", "alice@example.com", "hash", Role.USER);
        ReflectionTestUtils.setField(alice, "id", 1L);
        User bob = new User("bob", "bob@example.com", "hash", Role.USER);
        ReflectionTestUtils.setField(bob, "id", 2L);
        BorrowRecord record = createOwnedRecord(99L, alice);
        when(borrowRecordRepository.findDetailedById(99L)).thenReturn(Optional.of(record));

        assertThrows(AccessDeniedException.class,
                () -> borrowService.findByIdWithOwnershipCheck(99L, new CustomUserDetails(bob)));
    }

    @Test
    @DisplayName("ADMIN can view any user's borrow record")
    void findByIdWithOwnershipCheck_adminAllowed() {
        User alice = new User("alice", "alice@example.com", "hash", Role.USER);
        ReflectionTestUtils.setField(alice, "id", 1L);
        User admin = new User("admin", "admin@example.com", "hash", Role.ADMIN);
        ReflectionTestUtils.setField(admin, "id", 99L);
        BorrowRecord record = createOwnedRecord(99L, alice);
        when(borrowRecordRepository.findDetailedById(99L)).thenReturn(Optional.of(record));

        BorrowRecordResponse response = borrowService.findByIdWithOwnershipCheck(99L, new CustomUserDetails(admin));
        assertEquals(1L, response.ownerUserId());
    }
}
