package com.example.booksapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "borrow_records")
public class BorrowRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "borrower_name", nullable = false, length = 120)
    private String borrowerName;

    @Column(name = "borrowed_at", nullable = false, updatable = false)
    private Instant borrowedAt;

    @Column(name = "returned_at")
    private Instant returnedAt;

    @Column(nullable = false, length = 20)
    private String status;

    protected BorrowRecord() {
    }

    public BorrowRecord(Book book, String borrowerName) {
        this(book, null, borrowerName);
    }

    public BorrowRecord(Book book, User user, String borrowerName) {
        this.book = book;
        this.user = user;
        this.borrowerName = borrowerName;
        this.borrowedAt = Instant.now();
        this.status = "BORROWED";
    }

    public void markReturned() {
        this.returnedAt = Instant.now();
        this.status = "RETURNED";
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getBorrowerName() { return borrowerName; }
    public Instant getBorrowedAt() { return borrowedAt; }
    public Instant getReturnedAt() { return returnedAt; }
    public String getStatus() { return status; }
}
