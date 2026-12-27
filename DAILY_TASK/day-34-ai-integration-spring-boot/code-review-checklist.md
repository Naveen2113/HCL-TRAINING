# Day 34 — Code Review Checklist (Categories Module)

| # | Check Item | Status | Notes |
|---|------------|--------|-------|
| 1 | DTOs used instead of exposing JPA entities | PASS | `CategoryRequest` / `CategoryResponse` / `PagedResponse` |
| 2 | Correct HTTP status codes (`200`, `201`, `204`, `400`, `404`, `409`, `500`) | PASS | Verified via `CategoryController` & MockMvc tests |
| 3 | Noun-based REST endpoint URLs (no verbs) | PASS | `/api/categories` and `/api/categories/{id}` |
| 4 | `@Valid` present on all request bodies | PASS | Applied on `POST` and `PUT` |
| 5 | Bean Validation annotations on request DTO | PASS | `@NotBlank`, `@Size`, `@Min` |
| 6 | Constructor injection (no `@Autowired` field injection) | PASS | `private final` fields in service & controller |
| 7 | Pagination & safe sorting implemented | PASS | `Pageable` clamped to `<= 50`, allowlisted sort fields |
| 8 | `@Transactional` boundaries in service layer | PASS | `readOnly = true` class-level, write override |
| 9 | Centralized exception handling (`@RestControllerAdvice`) | PASS | `ApiExceptionHandler` returns RFC 7807 `ProblemDetail` |
| 10 | Thin controllers (no business logic) | PASS | Controllers only delegate to `CategoryService` |
| 11 | Flyway migration manages schema | PASS | `V3__create_categories_and_link_books.sql` |
| 12 | Optimistic locking (`@Version`) enforced | PASS | Stale version returns `409 Conflict` |
