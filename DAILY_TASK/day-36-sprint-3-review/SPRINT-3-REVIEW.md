# Day 36 — Sprint 3 Review (Swagger Demo)

## 1. Project Overview

The **Books API** (`com.example.booksapi`) is a Spring Boot 3.5.9 / Java 17 RESTful service built progressively across Days 30–35 (Validation, OpenAPI 3.0 / Swagger UI, Spring Data JPA, Flyway migrations, Author/Book/Category relationships, pagination, transactional borrowing, and optimistic locking). It is now consolidated and extended in `day-36-to-day-40/` with full Spring Security, JWT auth, AI security review, and comprehensive JUnit 5 testing.

## 2. Swagger UI & OpenAPI URLs

| Resource | URL |
| --- | --- |
| Swagger UI | `http://localhost:8080/swagger-ui.html` (redirects to `/swagger-ui/index.html`) |
| OpenAPI 3.0 JSON Specification | `http://localhost:8080/v3/api-docs` |
| H2 Console (dev profile only) | `http://localhost:8080/h2-console` |

Swagger UI includes an HTTP Bearer JWT security scheme (`bearerAuth`). Click **Authorize**, paste the 5-minute access token from `POST /auth/login`, and test protected endpoints directly in the browser.

## 3. Available REST API Endpoints

### Authentication (`/auth`)
| Method | Endpoint | Auth | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Public | `201`, `400`, `409` |
| `POST` | `/auth/login` | Public | `200`, `400`, `401` |
| `POST` | `/auth/refresh` | Public | `200`, `400`, `401` |
| `POST` | `/auth/logout` | Authenticated | `204`, `401` |
| `GET` | `/auth/me` | Authenticated | `200`, `401` |

### Books (`/api/books`)
| Method | Endpoint | Auth | Status Codes |
| --- | --- | --- | --- |
| `GET` | `/api/books` (paginated & sorted) | `USER`, `ADMIN` | `200`, `400`, `401` |
| `GET` | `/api/books/search?title=&author=&isbn=` | `USER`, `ADMIN` | `200`, `401` |
| `GET` | `/api/books/{id}` | `USER`, `ADMIN` | `200`, `401`, `404` |
| `POST` | `/api/books` | `ADMIN` | `201`, `400`, `401`, `403`, `404`, `409` |
| `PUT` | `/api/books/{id}` | `ADMIN` | `200`, `400`, `401`, `403`, `404`, `409` |
| `PATCH` | `/api/books/{id}` | `ADMIN` | `200`, `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/books/{id}` | `ADMIN` | `204`, `401`, `403`, `404` |
| `POST` | `/api/books/{id}/borrows` | `USER`, `ADMIN` | `201`, `400`, `401`, `404`, `409` |
| `POST` | `/api/books/{id}/returns` | Owner / `ADMIN` | `200`, `400`, `401`, `403`, `404`, `409` |
| `GET` | `/api/books/{id}/borrows` | `ADMIN` | `200`, `401`, `403`, `404` |

### Authors (`/api/authors`)
| Method | Endpoint | Auth | Status Codes |
| --- | --- | --- | --- |
| `GET` | `/api/authors` | `USER`, `ADMIN` | `200`, `401` |
| `GET` | `/api/authors/{id}` | `USER`, `ADMIN` | `200`, `401`, `404` |
| `GET` | `/api/authors/{id}/books` | `USER`, `ADMIN` | `200`, `401`, `404` |
| `POST` | `/api/authors` | `ADMIN` | `201`, `400`, `401`, `403`, `409` |
| `PUT` | `/api/authors/{id}` | `ADMIN` | `200`, `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/authors/{id}` | `ADMIN` | `204`, `401`, `403`, `404`, `409` |

### Categories (`/api/categories`)
| Method | Endpoint | Auth | Status Codes |
| --- | --- | --- | --- |
| `GET` | `/api/categories` (paginated) | `USER`, `ADMIN` | `200`, `400`, `401` |
| `GET` | `/api/categories/{id}` | `USER`, `ADMIN` | `200`, `401`, `404` |
| `POST` | `/api/categories` | `ADMIN` | `201`, `400`, `401`, `403`, `409` |
| `PUT` | `/api/categories/{id}` | `ADMIN` | `200`, `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/categories/{id}` | `ADMIN` | `204`, `401`, `403`, `404` |

### Borrows & Admin (`/api/borrows`, `/api/admin`)
| Method | Endpoint | Auth | Status Codes |
| --- | --- | --- | --- |
| `GET` | `/api/borrows/my` | `USER`, `ADMIN` | `200`, `401` |
| `GET` | `/api/borrows/{id}` | Owner / `ADMIN` | `200`, `401`, `403`, `404` |
| `GET` | `/api/admin/users` | `ADMIN` | `200`, `401`, `403` |
| `PUT` | `/api/admin/users/{id}/role?role=` | `ADMIN` | `200`, `401`, `403`, `404` |

## 4. Endpoint Testing & Validation Summary

- All endpoints declare Bean Validation (`@Valid`, custom `@ValidIsbn`) and RFC 7807 `ProblemDetail` error payloads via `ApiExceptionHandler`.
- `BooksApiIntegrationTest.openApiDocsAndSwaggerUiAreAvailable` confirms `/v3/api-docs` exposes every domain, auth, borrow, and admin path plus `components.securitySchemes.bearerAuth`, `/swagger-ui/index.html` returns `200 OK`, and `/swagger-ui.html` redirects cleanly (`3xx`).
- Category CRUD, pagination/sorting without N+1 queries, optimistic locking `409 Conflict`, and checked-exception transaction rollback are all verified automatically.

## 5. What Went Well
- Clean layered architecture (`controller` → `service` → `repository` → `model` / `dto`).
- Flyway migrations (`V1`–`V4`) keep schema evolution reproducible across H2 (MySQL mode) and MySQL 8+.
- Consistent RFC 7807 `ProblemDetail` responses for validation, not found, conflicts, `401`, and `403`.
- Complete Swagger/OpenAPI annotations with realistic request examples and Bearer JWT support.

## 6. What Needs Improvement
- Add rate limiting on `/auth/login`, `/auth/register`, and `/auth/refresh`.
- Add optimistic locking `version` field to `AuthorRequest` for parity with `BookRequest` and `CategoryRequest`.
- Add automated scheduled cleanup for expired rows in `revoked_access_tokens` and `refresh_tokens`.

## 7. Sprint 4 Backlog
1. **Day 37:** Spring Security + DB-backed `User`/`Role` + `BCryptPasswordEncoder` + RBAC + `@PreAuthorize` + custom 401/403 JSON.
2. **Day 38:** Stateless HS256 JWT (5-minute expiry) + refresh token rotation & reuse detection + logout revocation + IDOR ownership checks.
3. **Day 39:** AI-assisted Security Flaw Hunt (3 isolated insecure configs + production security audit).
4. **Day 40:** `FeeCalculator` + `LateFeeStrategy` implementations + comprehensive JUnit 5 parameterized & Mockito test suite.

## 8. Sprint 4 Development Plan
- **Phase 1:** Add `spring-boot-starter-security`, `spring-security-test`, `jjwt` (`0.12.6`), and Flyway `V4` migration.
- **Phase 2:** Implement authentication filter, JWT service, refresh rotation, logout `jti` denylist, and ownership enforcement in `BorrowService`.
- **Phase 3:** Build isolated `security-flaw-hunt/` examples and remediate findings discovered in the production filter chain.
- **Phase 4:** Implement `FeeCalculator` / `LateFeeStrategy` and validate the entire project with `mvn clean test`.
