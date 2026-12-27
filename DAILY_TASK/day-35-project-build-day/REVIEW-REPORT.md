# Day 35 — Code Review & Issue Resolution Report

## Issues Found & Resolved During Consolidation

| # | Area | Finding | Resolution |
|---|------|---------|------------|
| 1 | `BookController` / `AuthorController` (from `DAY-30`) | Controllers returned raw JPA entities (`Book`, `Author`), risking lazy-loading exceptions and JSON recursion once `@OneToMany` was added. | Replaced all controller return types with immutable DTOs (`BookResponse`, `AuthorResponse`, `CategoryResponse`, `BorrowRecordResponse`, `PagedResponse<T>`). |
| 2 | `BookRepository` (observed in Day 31 runtime log) | `GET /api/books` fired `1 + N` SELECT queries (1 for books + 2 for authors). | Added `@EntityGraph(attributePaths = {"author", "category"})` on `findAll(Pageable)` and `JOIN FETCH` on JPQL queries. |
| 3 | Schema & `ddl-auto` (from `DAY-30`) | `DAY-30` used `spring.jpa.hibernate.ddl-auto=create-drop`. | Switched to Flyway migrations (`V1`–`V3`) with `spring.jpa.hibernate.ddl-auto=validate` and `spring.jpa.open-in-view=false`. |
| 4 | `Book` ↔ `Category` alignment | After adding `V3__create_categories_and_link_books.sql`, `books.category_id` had no JPA mapping on `Book`. | Added optional `@ManyToOne(fetch = FetchType.LAZY) Category category` on `Book`, updated `BookResponse`, `BookRepository` fetch graphs, and `BookService.toResponse`. |
| 5 | `BorrowService` duplication | Initial draft had both `borrowBook` (throwing unchecked `IllegalStateException`) and `borrowBookWithCheckedRollback`. | Consolidated into one clean `borrowBook` method throwing checked `BookBorrowException` with `@Transactional(propagation = REQUIRED, rollbackFor = BookBorrowException.class)`. |
| 6 | Swagger UI redirect bug (caught by `BooksApiIntegrationTest`) | Setting `springdoc.swagger-ui.path=/swagger-ui/index.html` caused `GET /swagger-ui/index.html` to return `302` redirecting to `/swagger-ui/swagger-ui/index.html`. | Changed `springdoc.swagger-ui.path=/swagger-ui.html` so `/swagger-ui/index.html` serves `200 OK` directly and `/swagger-ui.html` redirects cleanly. |
| 7 | `BookService` / `CategoryService` exceptions | Missing records used raw `NoSuchElementException`; duplicate constraints relied on raw SQL exceptions. | Added `ResourceNotFoundException`, `DuplicateResourceException`, and `BookBorrowException` mapped cleanly to RFC 7807 `ProblemDetail` (`404` / `409`). |
| 8 | Global `500` handling | `DAY-30`'s `ApiExceptionHandler` lacked a catch-all `500` handler and `OptimisticLockException` handler. | Added handlers for `OptimisticLockingFailureException`, `OptimisticLockException`, `MethodArgumentTypeMismatchException`, and catch-all `Exception` (`500`). |

## Honest Remaining Notes

- Local MySQL server / `mysql` CLI / Docker are **not installed** on this machine, so the `mysql` profile (`application-mysql.properties`) could not be executed against a live MySQL instance here. All Flyway migrations (`V1`–`V3`) and `ddl-auto=validate` were verified against H2 in `MODE=MySQL`.
- GitHub Copilot was **not used** in Day 34; Antigravity was used and disclosed honestly in [`../day-34-ai-integration-spring-boot/AI-USAGE.md`](../day-34-ai-integration-spring-boot/AI-USAGE.md).
- Inside the Windows sandbox, Mockito's ByteBuddy dynamic agent attach requires access to the JDK Attach named pipe (`\\.\pipe\javatool*`), so `mvn test -o` was executed outside the sandbox for the final green test run.
