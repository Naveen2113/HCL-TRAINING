# Day 35 — Test Results

Command executed:

```bash
mvn -f DAILY_TASK\day-35-project-build-day\pom.xml test -o
```

Environment: Java `17.0.18`, Maven `3.9.16`, Spring Boot `3.5.9`, Flyway `11.7.2`, H2 `2.3.232` (`MODE=MySQL`, `ddl-auto=validate`).

## Summary

| Test Class | Type | Tests Run | Failures | Errors | Skipped | Time |
|------------|------|-----------|----------|--------|---------|------|
| `BooksApiMockMvcTest` | `@WebMvcTest` (MockMvc) | 6 | 0 | 0 | 0 | 3.003 s |
| `BooksApiIntegrationTest` | `@SpringBootTest` + MockMvc + Flyway | 6 | 0 | 0 | 0 | 5.188 s |
| `BookServiceUnitTest` | JUnit 5 + Mockito | 7 | 0 | 0 | 0 | 0.339 s |
| `CategoryServiceUnitTest` | JUnit 5 + Mockito | 5 | 0 | 0 | 0 | 0.071 s |
| **Total** | | **24** | **0** | **0** | **0** | **12.079 s** |

**Build Status:** `BUILD SUCCESS`

## Key Integration Verifications (`BooksApiIntegrationTest`)

1. Flyway applied `V1__create_books_table.sql`, `V2__create_authors_and_link_books.sql`, and `V3__create_categories_and_link_books.sql` (`v3` in `0.041 s`) with `spring.jpa.hibernate.ddl-auto=validate`.
2. Derived queries (`findByTitle`, `findByAuthor_NameContainingIgnoreCase`, `findByIsbn`), JPQL (`findByAuthorContainingIgnoreCase`, `findByGenreSinceYear`), and native SQL (`findRecentBooksNative`) passed.
3. Pagination & sorting (`?page=0&size=1&sort=title,asc` and `?page=0&size=2&sort=author,desc`) passed.
4. Transactional borrowing decremented `availableCopies` (`2 → 1`), rolled back cleanly when duplicate borrow threw checked `BookBorrowException` (count stayed `1`, borrow records stayed `1`), and returning restored `1 → 2`.
5. Optimistic locking threw `OptimisticLockingFailureException` on concurrent JPA writes and returned HTTP `409 Conflict` (`Concurrent modification conflict`) on stale-version `PUT /api/books/{id}`.
6. `Category` CRUD lifecycle (`POST` 201, duplicate `409`, `GET` paged `200`, `PUT` `200`, stale version `PUT` `409`, `DELETE` `204`, missing `GET` `404`) passed.
7. `GET /v3/api-docs` (`200 OK`), `GET /swagger-ui/index.html` (`200 OK`), and `GET /swagger-ui.html` (`302`) passed.
