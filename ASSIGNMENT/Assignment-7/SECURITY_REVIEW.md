# Security Review — Sample Insecure Spring Security Configuration

This document fulfills **Requirement 5** of Assignment 7 by reviewing an **intentionally insecure** Spring Security + JWT configuration, identifying **12 concrete security weaknesses**, explaining the risk of each in plain language, and showing how to fix them (including how the actual `Assignment-7` application addresses them).

> **Warning:** Never copy the insecure sample below into a real application.

---

## Insecure Sample Configuration (Anti-Pattern)

```java
// WARNING: INTENTIONALLY INSECURE SAMPLE — DO NOT USE
@Configuration
@EnableWebSecurity
public class InsecureSecurityConfig {

    private static final String SECRET = "secret123"; // Weak, hardcoded secret

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(req -> {
                CorsConfiguration cfg = new CorsConfiguration();
                cfg.setAllowedOrigins(List.of("*"));
                cfg.setAllowedMethods(List.of("*"));
                cfg.setAllowedHeaders(List.of("*"));
                cfg.setAllowCredentials(true);
                return cfg;
            }))
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                .anyRequest().authenticated() // No role-based checks!
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); // Stores plaintext passwords!
    }

    public String createToken(String username) {
        // No expiration ("exp"), no issuer ("iss"), weak signing secret!
        return Jwts.builder()
            .subject(username)
            .signWith(Keys.hmacShaKeyFor(SECRET.getBytes())) // Too short!
            .compact();
    }

    public String getUsernameWithoutVerification(String token) {
        // Decodes payload without verifying signature or expiration!
        String payload = new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]));
        return payload; // Trusting unverified client input!
    }

    public void logLoginAttempt(String username, String password, String jwt) {
        log.info("User {} logged in with password {} and token {}", username, password, jwt);
    }
}
```

---

## Identified Security Weaknesses & Solutions (12 Findings)

### 1. Plaintext Password Storage (`NoOpPasswordEncoder`)
- **Severity:** Critical
- **Risk:** If the database, backup, or logs are leaked, attackers immediately obtain every user's real password—and can reuse them on other websites (credential stuffing).
- **Solution:** Always hash passwords with a slow, salted adaptive hashing algorithm such as **`BCryptPasswordEncoder`** (or Argon2id).
- **How Assignment 7 fixes it:** `SecurityConfig.passwordEncoder()` returns `new BCryptPasswordEncoder()`, and `DataInitializer` encodes both seeded user passwords before saving them.

---

### 2. Hardcoded, Weak JWT Secret Key
- **Severity:** Critical
- **Risk:** Anyone with access to the Git repository can read `"secret123"`, and short predictable keys can be brute-forced offline in seconds. An attacker can then forge valid `ADMIN` JWTs for any user.
- **Solution:** Use a cryptographically random secret of **at least 256 bits (32 bytes)** for HS256 (or asymmetric RS256/ES256 keys). Load it from an environment variable or secrets manager (AWS Secrets Manager, Azure Key Vault, HashiCorp Vault) and never commit production secrets to Git.
- **How Assignment 7 fixes it:** `application.properties` reads `${JWT_SECRET:...}` (a dev-only fallback is documented as unsafe for production), and `JwtUtil` enforces a minimum decoded length of **32 bytes (256 bits)** at startup.

---

### 3. Skipping JWT Signature Verification (Trusting Unverified Payload)
- **Severity:** Critical
- **Risk:** Decoding the Base64URL payload without verifying the signature lets any attacker edit `"role": "STUDENT"` to `"role": "ADMIN"`, send the altered token, and gain full admin privileges. It also leaves the app vulnerable to unsigned (`alg: none`) tokens.
- **Solution:** Always parse tokens with a strict verification step that validates the cryptographic signature, expected algorithm, and issuer before reading any claims.
- **How Assignment 7 fixes it:** `JwtUtil.parseAndValidateClaims()` calls `Jwts.parser().verifyWith(signingKey).requireIssuer(issuer).build().parseSignedClaims(token)`.

---

### 4. Missing Token Expiration (`exp`) Claim
- **Severity:** High
- **Risk:** A JWT with no `exp` claim remains valid forever. If a user's laptop is compromised, a token leaks in proxy logs, or an employee leaves, the stolen token provides permanent unauthorized access.
- **Solution:** Always set a short `exp` claim (for example, 5–15 minutes in production; 1 hour in this training demo) and reject expired tokens on every request.
- **How Assignment 7 fixes it:** `JwtUtil.generateToken()` sets both `iat` and `exp`, and `JwtAuthenticationFilter` explicitly catches `ExpiredJwtException` and returns `401 Unauthorized`.

---

### 5. Missing Role-Based Access Control (RBAC)
- **Severity:** High
- **Risk:** Using only `.anyRequest().authenticated()` lets **any** logged-in `STUDENT` call administrative endpoints such as `/api/admin/dashboard`. This is a classic **Broken Function Level Authorization** flaw (OWASP API5:2023).
- **Solution:** Enforce least-privilege access per route and/or method using `hasRole(...)`, `hasAnyRole(...)`, or `@PreAuthorize(...)`, and load authoritative roles from the database (or trusted claims) into `SecurityContextHolder`.
- **How Assignment 7 fixes it:** `SecurityConfig` restricts `/api/admin/**` to `hasRole("ADMIN")` and `/api/student/**` to `hasAnyRole("STUDENT", "ADMIN")`, returning `403 Forbidden` when a `STUDENT` attempts to access an admin endpoint.

---

### 6. Overly Permissive CORS (`allowedOrigins("*")` + `allowCredentials(true)`)
- **Severity:** High
- **Risk:** Allowing every origin (`*`), method, and header with credentials enabled lets malicious third-party websites make authenticated cross-origin requests from a user's browser and read sensitive responses. (Spring also throws an error with raw `*` + credentials in newer versions, tempting developers to use `allowedOriginPatterns("*")`—which is still unsafe.)
- **Solution:** Configure an explicit allowlist of trusted frontend origins (e.g., `https://app.example.com`), restrict allowed HTTP methods and headers, and enable credentials only when strictly required.
- **How Assignment 7 fixes it:** Wildcard CORS is not enabled; API requests are designed for explicit same-origin or explicitly configured clients.

---

### 7. Publicly Exposing the H2 Console with `frameOptions().disable()`
- **Severity:** High
- **Risk:** Leaving `/h2-console/**` open with `.permitAll()` gives attackers direct access to a database administration screen where they can inspect data, modify roles, or execute destructive SQL. Disabling `X-Frame-Options` globally also makes the application vulnerable to **clickjacking**.
- **Solution:** Disable the H2 console (`spring.h2.console.enabled=false`) outside trusted local debugging and keep `X-Frame-Options: DENY` enabled.
- **How Assignment 7 fixes it:** `spring.h2.console.enabled=false` is set in `application.properties`, and `SecurityConfig` explicitly sets `.frameOptions(frame -> frame.deny())`.

---

### 8. Not Enforcing `SessionCreationPolicy.STATELESS`
- **Severity:** Medium
- **Risk:** Without `SessionCreationPolicy.STATELESS`, Spring Security may create server-side `JSESSIONID` HTTP sessions after authentication. That wastes server memory, breaks horizontal scaling, and reintroduces session-cookie attacks (including **CSRF**).
- **Solution:** Explicitly set `.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))` for pure JWT APIs, and disable unused `formLogin` and `httpBasic`.
- **How Assignment 7 fixes it:** `SecurityConfig` sets `SessionCreationPolicy.STATELESS` and disables both `formLogin` and `httpBasic`.

---

### 9. Logging Passwords and Raw JWT Tokens
- **Severity:** High
- **Risk:** Log files are often aggregated, shipped to third-party tools, and read by many developers. Writing plaintext passwords or full Bearer tokens to logs allows anyone with log access to impersonate users immediately.
- **Solution:** Never log passwords, secrets, Authorization headers, or raw JWTs. Log only safe metadata such as event type, endpoint path, and HTTP status.
- **How Assignment 7 fixes it:** `JwtAuthenticationFilter` logs only the request URI on debug failures—never the token itself. `AuthService` never logs submitted passwords.

---

### 10. Missing Consistent `401`/`403` Handlers & Stack Trace Exposure
- **Severity:** Medium
- **Risk:** Default error pages can leak framework versions, internal class names, or stack traces, helping attackers map out vulnerabilities. Returning `403` or `500` when a token is missing/expired also breaks API contracts.
- **Solution:** Implement custom `AuthenticationEntryPoint` (`401`) and `AccessDeniedHandler` (`403`) handlers plus a `@RestControllerAdvice` global exception handler that returns clean, generic JSON errors. Disable stack traces in HTTP responses.
- **How Assignment 7 fixes it:** `JwtAuthenticationEntryPoint`, `CustomAccessDeniedHandler`, and `GlobalExceptionHandler` return consistent JSON `ErrorResponse` objects, and `server.error.include-stacktrace=never` / `server.error.include-message=never` are set in `application.properties`.

---

### 11. Missing Security Response Headers
- **Severity:** Medium
- **Risk:** Omitting browser defense headers leaves clients more exposed to MIME-type sniffing (`X-Content-Type-Options`), clickjacking (`X-Frame-Options`), referrer leakage (`Referrer-Policy`), and SSL-stripping attacks (missing HSTS behind HTTPS).
- **Solution:** Enable `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, and enforce HTTPS with HSTS (`Strict-Transport-Security`) in production.
- **How Assignment 7 fixes it:** `SecurityConfig` explicitly enables `frameOptions(deny)`, `contentTypeOptions`, and `referrerPolicy(NO_REFERRER)`. (HSTS should be enabled at the TLS-terminating reverse proxy/gateway or Spring config when deployed over HTTPS.)

---

### 12. Missing Input Validation & Login Error Enumeration
- **Severity:** Medium
- **Risk:** Accepting unvalidated login payloads can cause unexpected errors or overly large inputs hitting BCrypt (CPU denial-of-service). Returning different messages like `"User not found"` vs `"Wrong password"` also lets attackers enumerate valid usernames.
- **Solution:** Validate DTOs with Jakarta Bean Validation (`@NotBlank`, `@Size`), return a single generic `"Invalid username or password."` error on failed login, and add rate limiting / account lockout in production.
- **How Assignment 7 fixes it:** `LoginRequest` validates `@NotBlank` and `@Size` constraints, and `GlobalExceptionHandler` returns a generic `401` message (`"Invalid username or password."`) on `BadCredentialsException`.

---

## Important Note on CSRF in Stateless JWT APIs

In the insecure sample, `csrf.disable()` appears without explanation. Disabling CSRF is:
- **Acceptable** for this API because it uses `SessionCreationPolicy.STATELESS`, disables cookies/form login, and authenticates exclusively via the `Authorization: Bearer <token>` header (browsers do not automatically attach custom `Authorization` headers on cross-site requests).
- **Unsafe** if you switch to storing JWTs or **refresh tokens** in browser cookies. In cookie-based designs, you **must** re-enable CSRF protection and set `SameSite=Strict` or `SameSite=Lax`.

---

## Additional Production Hardening Recommendations (Beyond Assignment Scope)

1. **HTTPS / TLS everywhere:** Never transmit credentials or Bearer tokens over plain HTTP.
2. **Rate limiting & brute-force protection:** Throttle `POST /api/auth/login` by IP/username to stop password guessing.
3. **Refresh tokens (not implemented in this project):** If added later, keep access tokens very short-lived (5–15 min), store refresh tokens in `HttpOnly` + `Secure` + `SameSite` cookies, rotate them on every use, hash them in server storage, and implement reuse detection for instant revocation.
4. **Centralized secret rotation:** Support rotating signing keys cleanly (e.g., JWT `kid` header with asymmetric RS256/ES256 key pairs).
5. **Real database & least-privilege DB user:** Replace the H2 in-memory database with PostgreSQL/MySQL and a dedicated low-privilege database account.
