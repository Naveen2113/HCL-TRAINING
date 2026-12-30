# Day 39 — AI Security Flaw Hunt Report

Three **isolated** AI-generated Spring Security examples are stored under [`security-flaw-hunt/`](security-flaw-hunt/) and explicitly **excluded** from Maven compilation (`<exclude>day-39-ai-integration-security/**</exclude>`).

## Example 1 — `Example1ExcessivePermitAllAndCsrf.java`
- **Flaws identified:**
  1. Excessive `permitAll()` on `/api/**`, `/admin/**`, `/actuator/**`, `/h2-console/**`.
  2. CSRF disabled without `SessionCreationPolicy.STATELESS`.
  3. `NoOpPasswordEncoder` (plain-text passwords).
  4. Wildcard CORS `*` combined with `allowCredentials(true)`.
  5. Missing custom 401/403 JSON handlers and HTTP security headers.
- **Why dangerous:** Anonymous takeover, CSRF attacks on session cookies, credential exposure on DB breach, cross-origin data theft.
- **Production fix:** [`../day-37-authentication-authorization/SecurityConfig.java`](../day-37-authentication-authorization/SecurityConfig.java) enforces `STATELESS`, `BCryptPasswordEncoder`, explicit CORS origin allowlist (`allowCredentials = false`), strict RBAC, custom RFC 7807 401/403 handlers, and `X-Frame-Options: DENY` (dev H2 console uses `SAMEORIGIN` only when enabled).
- **Verified by:** `BooksApiMockMvcTest` & `SecurityAndJwtIntegrationTest`.

## Example 2 — `Example2WeakJwtAndTokenLogging.java`
- **Flaws identified:**
  1. Hard-coded secret `"secret123"` in source code.
  2. Weak signing key (< 256 bits).
  3. Missing `exp`, `iss`, and `jti` claims.
  4. Logging raw JWT tokens in plain text.
  5. Decoding JWT payload without verifying signature or expiration.
- **Why dangerous:** Token forgery, permanent stolen tokens, leaked credentials in logs, complete auth bypass.
- **Production fix:** [`../day-38-jwt-authentication/JwtService.java`](../day-38-jwt-authentication/JwtService.java) & [`JwtAuthenticationFilter.java`](../day-38-jwt-authentication/JwtAuthenticationFilter.java) load `JWT_SECRET` from env vars, enforce ≥ 32-byte keys, set 5-min `exp` + `iss` + `jti`, verify signature & revocation denylist, and never log tokens.
- **Verified by:** `JwtServiceUnitTest` & `SecurityAndJwtIntegrationTest`.

## Example 3 — `Example3IdorAndPrivilegeEscalation.java`
- **Flaws identified:**
  1. Mass assignment accepting `role` from public registration request.
  2. Storing/returning plain-text password.
  3. Missing ownership check (IDOR) on `/insecure/borrows/{id}`.
  4. Missing `@PreAuthorize("hasRole('ADMIN')")` on admin endpoints.
- **Why dangerous:** Any user can become `ADMIN`, read/modify other users' private records, or execute destructive admin actions.
- **Production fix:** `RegisterRequest` excludes `role`; `AuthService` forces `Role.USER` + BCrypt; `UserResponse` omits `passwordHash`; `BorrowService` enforces owner-or-`ADMIN`; `AdminController` applies `@PreAuthorize("hasRole('ADMIN')")`.
- **Verified by:** `BorrowServiceUnitTest` & `SecurityAndJwtIntegrationTest`.
