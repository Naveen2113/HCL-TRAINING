# Day 39 — AI Usage & Production Security Review (`AI-USAGE.md`)

## 1. AI Assistance Log (Days 36–40)
- **Day 36:** Audited controllers, DTO validation, OpenAPI annotations, and RFC 7807 error responses; added Bearer JWT Swagger security scheme.
- **Day 37:** Designed database-backed `User`/`Role`, `BCryptPasswordEncoder`, `CustomUserDetailsService`, `SecurityConfig`, and RFC 7807 401/403 handlers.
- **Day 38:** Implemented HS256 `JwtService` (5-min expiry), `JwtAuthenticationFilter`, SHA-256 refresh token rotation with replay detection, logout `jti` revocation, Mermaid sequence diagram, and IDOR ownership checks.
- **Day 39:** Authored 3 isolated vulnerable examples inside `security-flaw-hunt/` and audited the actual production filter chain.
- **Day 40:** Built `FeeCalculator`, `LateFeeStrategy` implementations, parameterized JUnit 5 tests, Mockito tests, and integration tests.

## 2. Real Issues Identified & Fixed in the Production Codebase
1. **`GET /api/books/{id}/borrows` PII/IDOR exposure:** Restricted strictly to `ROLE_ADMIN`; added `GET /api/borrows/my` and ownership-checked `GET /api/borrows/{id}`.
2. **`@PreAuthorize` `AccessDeniedException` falling through to HTTP 500:** Added explicit `@ExceptionHandler` methods for `AccessDeniedException` (403), `InvalidTokenException` (401), and `AuthenticationException` (401) in `ApiExceptionHandler`.
3. **Conditional H2 console & clickjacking header:** Only permits `/h2-console/**` and `sameOrigin()` when `spring.h2.console.enabled=true` (dev profile only); defaults to `frameOptions().deny()`.
4. **Zero committed production secrets:** Required `${JWT_SECRET}` with no default in `application.properties` and `application-mysql.properties`; demo seeding requires explicit env vars.
5. **Refresh token replay & logout revocation:** Stored SHA-256 hashes, revoked all active sessions on reuse of a revoked refresh token, and denylisted logged-out access-token `jti` values until expiry.
6. **Fail-fast weak key rejection:** `JwtService` rejects blank secrets and keys shorter than 32 bytes (256 bits) at startup.
