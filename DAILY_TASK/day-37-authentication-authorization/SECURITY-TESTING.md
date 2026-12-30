# Day 37 — Security Testing Guide (Postman & Automated Verification)

## 1. Security Architecture Summary

| Concern | Implementation |
| --- | --- |
| User Store | Relational database table `users` (Flyway `V4__create_security_and_ownership_tables.sql`) |
| Password Hashing | `BCryptPasswordEncoder` (never stores plain-text passwords; hash prefix `$2a$`) |
| Roles | `Role.USER` (`ROLE_USER`), `Role.ADMIN` (`ROLE_ADMIN`) |
| UserDetails Loading | `CustomUserDetailsService` + `CustomUserDetails` |
| Method Security | `@EnableMethodSecurity` + `@PreAuthorize` on all domain & admin controllers |
| Session Policy | `SessionCreationPolicy.STATELESS` |
| CSRF | Disabled **with justification**: API authenticates exclusively via `Authorization: Bearer <jwt>` headers; no session cookies |
| CORS | Explicit origin allowlist via `app.cors.allowed-origins`; `allowCredentials = false`; no wildcard `*` |
| 401 / 403 JSON | `RestAuthenticationEntryPoint` and `RestAccessDeniedHandler` returning RFC 7807 `application/problem+json` |
| Security Headers | `X-Content-Type-Options: nosniff`, `Referrer-Policy`, `X-Frame-Options: DENY` (`SAMEORIGIN` only when dev H2 console enabled) |

## 2. Postman Test Cases

### Test 1 — Public Registration & BCrypt Verification
- `POST http://localhost:8080/auth/register` with `{"username":"reader1","email":"reader1@example.com","password":"ReaderPassword@1","role":"ADMIN"}`
- **Expected:** `201 Created`, response has `"role": "USER"` (privilege escalation ignored), no password exposed.
- Verify in DB (`SELECT id, username, role, password_hash FROM users;`): hash begins with `$2a$10$`.

### Test 2 — Unauthenticated Request → Custom 401 JSON
- `GET http://localhost:8080/api/books` (no `Authorization` header)
- **Expected:** `401 Unauthorized`, `application/problem+json` with `"title": "Unauthorized"`.

### Test 3 — USER Accesses Permitted Endpoint → 200 OK
- `GET http://localhost:8080/api/books` with `Authorization: Bearer <USER_TOKEN>`
- **Expected:** `200 OK` paginated response.

### Test 4 — USER Denied ADMIN-Only Endpoint → Custom 403 JSON
- `GET http://localhost:8080/api/admin/users` with `Authorization: Bearer <USER_TOKEN>`
- `POST http://localhost:8080/api/categories` with `Authorization: Bearer <USER_TOKEN>`
- **Expected:** `403 Forbidden`, `application/problem+json` with `"title": "Forbidden"`.

### Test 5 — ADMIN Accesses ADMIN-Only Endpoint → 200 / 201
- `GET http://localhost:8080/api/admin/users` with `Authorization: Bearer <ADMIN_TOKEN>` → `200 OK`.
- `POST http://localhost:8080/api/categories` with `Authorization: Bearer <ADMIN_TOKEN>` → `201 Created`.

## 3. Automated Verification
Covered by `BooksApiMockMvcTest` and `SecurityAndJwtIntegrationTest`. See [`../day-40-junit-5/JUNIT-TEST-REPORT.md`](../day-40-junit-5/JUNIT-TEST-REPORT.md).
