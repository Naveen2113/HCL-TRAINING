# Day 33 — Spring Data JPA Part 2 (Relationships, Pagination, N+1, Transactions & Locking)

This task extends the Books API in [`../day-35-project-build-day`](../day-35-project-build-day) with normalized entity relationships, pagination & sorting, N+1 query elimination, transactional book borrowing with checked-exception rollback, and optimistic locking.

## A. Entity Relationships

- **`Author` ↔ `Book`** ([`model/Author.java`](./model/Author.java), [`model/Book.java`](./model/Book.java)):
  - Owning side: `Book.author` (`@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "author_id", nullable = false)`).
  - Inverse side: `Author.books` (`@OneToMany(mappedBy = "author", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})`). `CascadeType.REMOVE` is deliberately excluded to prevent accidental mass deletion.
  - Infinite JSON recursion and `LazyInitializationException` are avoided by mapping every response to DTOs (`AuthorResponse`, `BookResponse`, `BorrowRecordResponse`, `PagedResponse<T>`) instead of returning raw JPA entities.

## B. Pagination & Sorting

- `GET /api/books?page=0&size=5&sort=title,asc`
- Uses Spring Data `Pageable` and `Sort` with an explicit allowlist mapping (`title`, `author`/`authorName` → `author.name`, `createdDate`/`createdAt` → `createdAt`, `publishedYear`, `genre`, `isbn`, `id`).
- Unsupported sort fields return HTTP `400 Bad Request` (`ProblemDetail`).

### Verified Output (Port 18081)

```json
GET /api/books?page=0&size=3&sort=title,asc  -> 200 OK
{"content":[{"id":4,"title":"1984",...},{"id":5,"title":"Animal Farm",...},{"id":6,"title":"Emma",...}],"page":0,"size":3,"totalElements":6,"totalPages":2,"first":true,"last":false,"sort":"title: ASC"}

GET /api/books?page=0&size=2&sort=author,desc -> 200 OK
```

## C. N+1 Query Problem — Before & After

- **Before (observed in Day 31 runtime log):**
  - `GET /api/books` issued `1` SELECT on `books` followed by `2` separate SELECTs on `authors` (1 + N queries).
- **After (verified in Day 33 runtime log):**
  - `BookRepository.findAll(Pageable)` uses `@EntityGraph(attributePaths = {"author"})`.
  - `BookRepository.findByAuthorContainingIgnoreCase` and `findAllWithAuthor` use JPQL `JOIN FETCH`.
  - Hibernate logged **1 single SQL `JOIN` query** plus 1 `count` query for pagination, and **1 single `JOIN` query** for search.

## D. Transaction Management & Propagation

- Implemented in [`service/BorrowService.java`](./service/BorrowService.java):
  - `POST /api/books/{id}/borrows` — decrements `availableCopies`, flushes, validates no duplicate active loan, and inserts a `BorrowRecord`.
  - `POST /api/books/{id}/returns` — marks the active `BorrowRecord` as `RETURNED` and increments `availableCopies`.
  - `GET /api/books/{id}/borrows` — borrow/return audit history.
- **Rollback rule demonstrated:**
  - By default Spring rolls back only on unchecked (`RuntimeException`/`Error`) exceptions.
  - `borrowBook` uses `@Transactional(propagation = Propagation.REQUIRED, rollbackFor = BookBorrowException.class)`.
  - It flushes the `availableCopies` decrement *before* throwing the checked `BookBorrowException` on a duplicate active loan — proving in integration tests (`BorrowAndLockingIntegrationTest`) that Spring rolls back the flushed inventory decrement atomically.
- **Propagation summary:**
  - `REQUIRED` (default, used here): joins existing transaction or creates a new one.
  - `REQUIRES_NEW`: suspends current transaction and starts an independent one (useful for independent audit logs).
  - `SUPPORTS`: joins if present, runs non-transactionally otherwise.
  - `MANDATORY`: requires an existing transaction or throws an exception.
  - `NEVER`: forbids an active transaction.

## E. Optimistic Locking (`@Version`)

- `@Version Long version` added to `Book` and `Author` (backed by Flyway [`V2__create_authors_and_link_books.sql`](./migration/V2__create_authors_and_link_books.sql)).
- `BookRequest` and `BookPatchRequest` accept an optional `version` field.
- Submitting a stale `version` (or triggering a concurrent JPA update) throws `OptimisticLockingFailureException` / `OptimisticLockException`.
- `ApiExceptionHandler` maps optimistic locking failures to **HTTP `409 Conflict`** RFC 7807 `ProblemDetail`.
- Verified in Day 35 integration tests (both stale-version API update and real concurrent transaction conflict).

## Files in This Folder

- [`README.md`](./README.md)
- [`model/`](./model/) — `Author.java`, `Book.java`, `BorrowRecord.java`
- [`repository/`](./repository/) — `AuthorRepository.java`, `BookRepository.java`, `BorrowRecordRepository.java`
- [`service/`](./service/) — `AuthorService.java`, `BookService.java`, `BorrowService.java`
- [`controller/`](./controller/) — `AuthorController.java`, `BookController.java`
- [`dto/`](./dto/) — `AuthorResponse.java`, `BookResponse.java`, `BorrowBookRequest.java`, `BorrowRecordResponse.java`, `PagedResponse.java`
- [`exception/`](./exception/) — `BookBorrowException.java`, `ApiExceptionHandler.java`
- [`migration/V2__create_authors_and_link_books.sql`](./migration/V2__create_authors_and_link_books.sql)
