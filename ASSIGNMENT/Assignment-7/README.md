# Assignment 7 - Spring Security and JWT Authentication

A complete **Spring Boot 3 (Java 17)** REST API demonstrating stateless **JWT authentication** (JJWT), **BCrypt password hashing**, **role-based access control (RBAC)** for `ADMIN` and `STUDENT` users, consistent `401`/`403` JSON error handling, automated tests, and a security review of common Spring Security misconfigurations.

---

## Tech Stack

- **Java 17**
- **Spring Boot 3.4.3**
- **Spring Security 6**
- **JJWT 0.12.6** (`io.jsonwebtoken`)
- **BCryptPasswordEncoder**
- **Spring Data JPA + H2 In-Memory Database**
- **Jakarta Bean Validation**
- **Maven**
- **JUnit 5 + Spring MockMvc**

---

## Project Structure

```text
Assignment-7/
├── src/
│   ├── main/
│   │   ├── java/com/hcl/assignment7/
│   │   │   ├── Assignment7Application.java
│   │   │   ├── config/
│   │   │   │   └── DataInitializer.java
│   │   │   ├── controller/
│   │   │   │   ├── AdminController.java
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── PublicController.java
│   │   │   │   └── StudentController.java
│   │   │   ├── dto/
│   │   │   │   ├── ApiMessageResponse.java
│   │   │   │   ├── DashboardResponse.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   ├── LoginResponse.java
│   │   │   │   └── StudentProfileResponse.java
│   │   │   ├── entity/
│   │   │   │   ├── Role.java
│   │   │   │   └── User.java
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java
│   │   │   ├── security/
│   │   │   │   ├── CustomAccessDeniedHandler.java
│   │   │   │   ├── CustomUserDetailsService.java
│   │   │   │   ├── JwtAuthenticationEntryPoint.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── JwtProperties.java
│   │   │   │   ├── JwtUtil.java
│   │   │   │   └── SecurityConfig.java
│   │   │   └── service/
│   │   │       ├── AuthService.java
│   │   │       └── UserService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/com/hcl/assignment7/
│       │   ├── Assignment7ApplicationTests.java
│       │   ├── SecurityIntegrationTest.java
│       │   └── security/
│       │       └── JwtUtilTest.java
│       └── resources/
│           └── application-test.properties
├── postman/
│   └── Assignment-7.postman_collection.json
├── README.md
├── SECURITY_REVIEW.md
├── pom.xml
└── .gitignore
```

---

## 1. Login-to-Protected-Request JWT Authentication Flow

```mermaid
flowchart TD
    A["Client (Browser / Postman)"] -->|"1. POST /api/auth/login (username, password)"| B["AuthController -> AuthService"]
    B -->|"2. Authenticate credentials"| C["AuthenticationManager + DaoAuthenticationProvider"]
    C -->|"3. Load user by username"| D["CustomUserDetailsService -> H2 Database"]
    C -->|"4. Compare raw password vs BCrypt hash"| E{"Password valid?"}
    E -->|"No"| F["401 Unauthorized (JSON ErrorResponse)"]
    E -->|"Yes"| G["JwtUtil signs JWT (sub, role, iss, iat, exp)"]
    G -->|"5. Return 200 OK with accessToken"| A

    A -->|"6. GET /api/student/profile (Authorization: Bearer JWT)"| H["JwtAuthenticationFilter"]
    H -->|"7. Verify signature, issuer, and exp"| I{"Token valid?"}
    I -->|"No (missing / tampered / expired)"| J["JwtAuthenticationEntryPoint -> 401 Unauthorized"]
    I -->|"Yes"| K["Load UserDetails & set SecurityContextHolder"]
    K -->|"8. AuthorizationFilter checks role"| L{"Has required role?"}
    L -->|"No (e.g., STUDENT -> /api/admin/dashboard)"| M["CustomAccessDeniedHandler -> 403 Forbidden"]
    L -->|"Yes"| N["Protected Controller executes -> 200 OK"]
```

### Beginner-Friendly Step-by-Step Walkthrough

1. **Login request:** The client sends a `POST` request to `/api/auth/login` with a JSON body containing `username` and `password`.
2. **Credential check:** Spring Security's `AuthenticationManager` delegates to `DaoAuthenticationProvider`.
3. **Database lookup:** `CustomUserDetailsService` loads the user and their assigned role from the H2 database.
4. **Password verification:** Spring compares the submitted password against the **BCrypt hash** stored in the database. Plaintext passwords are never stored.
5. **JWT creation:** On success, `JwtUtil` creates a signed JSON Web Token (JWT) containing:
   - `sub` (subject): username
   - `role`: `ADMIN` or `STUDENT`
   - `iss` (issuer): `hcl-assignment7`
   - `iat` (issued at): creation timestamp
   - `exp` (expiration): expiry timestamp (default: 1 hour)
6. **Protected request:** For later requests, the client sends the token in the HTTP header:
   ```http
   Authorization: Bearer <accessToken>
   ```
7. **JWT filter validation:** Before Spring Security checks roles, `JwtAuthenticationFilter` intercepts the request once, extracts the token, verifies its **HMAC-SHA256 signature**, **issuer**, and **expiration**, loads the current user from the database, and places the authenticated identity in `SecurityContextHolder`.
8. **Role authorization:** Spring Security checks the endpoint rules:
   - Missing, invalid, or expired token → **`401 Unauthorized`**
   - Valid token, wrong role → **`403 Forbidden`**
   - Valid token and allowed role → **`200 OK`** with the JSON response.

Because the API uses `SessionCreationPolicy.STATELESS`, the server does **not** create an HTTP session in memory. Every protected request is authenticated independently using its JWT.

---

## 2. Endpoints & Role-Based Access Control

### Seeded Test Users

Both users are seeded automatically at startup by `DataInitializer` with **BCrypt-hashed passwords**:

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | `ADMIN` |
| `student` | `student123` | `STUDENT` |

### Endpoint Access Matrix

| Method | Endpoint | Access Rule | Unauthenticated | `STUDENT` | `ADMIN` |
|---|---|---|---|---|---|
| `POST` | `/api/auth/login` | Public | `200` (or `401` if invalid) | `200` | `200` |
| `GET` | `/api/public/hello` | Public | `200` | `200` | `200` |
| `GET` | `/api/student/profile` | `STUDENT` or `ADMIN` | `401` | `200` | `200` |
| `GET` | `/api/student/dashboard` | `STUDENT` or `ADMIN` | `401` | `200` | `200` |
| `GET` | `/api/admin/dashboard` | `ADMIN` only | `401` | `403` | `200` |

> **Why `401` vs `403`?**
> - **`401 Unauthorized`** means *"We do not know who you are"* (missing, malformed, tampered, or expired JWT, or bad login credentials).
> - **`403 Forbidden`** means *"We know who you are, but your role does not allow this action"* (e.g., `STUDENT` calling `/api/admin/dashboard`).

---

## 3. JWT Concepts: Expiry, Signature Validation & Refresh-Token Risks

### What is inside a JWT?

A JWT has three Base64URL-encoded parts separated by dots (`.`):

```text
<Header>.<Payload>.<Signature>
```

- **Header:** Describes the token type (`JWT`) and signing algorithm (`HS256`).
- **Payload (Claims):** Holds data such as `sub`, `role`, `iss`, `iat`, and `exp`.
  > **Important:** The payload is **encoded, not encrypted**. Anyone who intercepts a JWT can decode and read its claims. Never put passwords or sensitive secrets inside a JWT.
- **Signature:** Computed using the header, payload, and the server's secret key.

### Token Expiry (`exp`)

Every access token generated by `JwtUtil` includes an `exp` claim (default `3600000` ms = 1 hour, configurable via `JWT_EXPIRATION_MS`).

- **Why expiry is critical:** A stolen stateless JWT stays valid until it expires because the server doesn't track active tokens in a session store.
- **What happens when it expires:** JJWT throws `ExpiredJwtException`, `JwtAuthenticationFilter` clears the security context, and `JwtAuthenticationEntryPoint` returns **`401 Unauthorized`** with `"JWT token has expired. Please log in again."`.
- **Best practice:** In production, use short access-token lifetimes (typically **5–15 minutes**).

### Signature Validation

When a request arrives with a Bearer token, `JwtUtil.parseAndValidateClaims(...)` verifies:

1. **Signature integrity:** Recomputes the HMAC-SHA256 signature using the server's secret key. If an attacker edits even one character in the payload (for example, changing `"role": "STUDENT"` to `"role": "ADMIN"`), the signature will not match and JJWT throws `SignatureException`.
2. **Expected algorithm / no unsigned tokens:** Using `.verifyWith(signingKey)` rejects tokens signed with `alg: none` or unexpected keys.
3. **Issuer check:** `.requireIssuer(issuer)` rejects tokens minted by other systems.
4. **Expiration check:** Rejects tokens whose `exp` timestamp is in the past.

The secret key is decoded from Base64 and validated at startup to be **at least 32 bytes (256 bits)** long.

### Refresh-Token Risks & Recommended Architecture

> **Scope note:** Refresh tokens are **NOT implemented** in this project. This application intentionally issues only a single access token (`accessToken`) with a configurable expiration to keep the assignment focused and avoid falsely advertising unimplemented features.

If you extend this API for production, issuing **refresh tokens** lets you keep access tokens short-lived (e.g., 10 minutes) without forcing users to log in constantly—but refresh tokens introduce serious risks if handled carelessly:

| Risk | Why It Happens | Recommended Mitigation |
|---|---|---|
| **Token theft via XSS** | Storing refresh tokens in `localStorage` or `sessionStorage` exposes them to injected JavaScript. | Store refresh tokens in **`HttpOnly`, `Secure`, `SameSite=Strict` (or `Lax`) cookies**, never in `localStorage`. (Note: cookie-based refresh endpoints need CSRF protection.) |
| **Long-lived replay attacks** | Refresh tokens live for days or weeks; if leaked, an attacker can keep minting new access tokens. | Use **Refresh Token Rotation**: every time a refresh token is used, invalidate it immediately and issue a brand-new refresh token. |
| **Stolen token reuse** | If an attacker and legitimate user both use the same rotated refresh token, two chains exist. | Implement **reuse detection**: store a token family ID in the database/Redis and revoke the entire family when an already-used token is presented. |
| **No logout / revocation** | Purely stateless refresh tokens cannot be cancelled when a user logs out or a password changes. | Store **only a cryptographic hash** (e.g., SHA-256) of each refresh token server-side so individual tokens or all user sessions can be revoked immediately. |
| **Scope/role escalation on refresh** | Blindly copying old roles from the refresh token keeps revoked privileges alive. | Always **re-read the user's current role and `enabled` status** from the database before issuing a new access token. |

---

## 4. Security Review

See [SECURITY_REVIEW.md](SECURITY_REVIEW.md) for an intentionally insecure sample Spring Security configuration along with **12 documented security weaknesses**, beginner-friendly risk explanations, and concrete remediations.

---

## 5. How to Run Locally

### Prerequisites

- **Java 17+**
- **Maven 3.8+**

### Run Tests

```bash
mvn test
```

### Start the Application

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

### Optional Environment Variables

| Variable | Default | Description |
|---|---|---|
| `JWT_SECRET` | Local dev Base64 fallback (see `application.properties`) | **Required override in production.** Must be Base64-encoded and decode to at least 32 bytes (256 bits). |
| `JWT_EXPIRATION_MS` | `3600000` (1 hour) | Access token lifetime in milliseconds. |

Generate a strong 256-bit+ Base64 secret in PowerShell:

```powershell
$bytes = New-Object byte[] 48
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

---

## 6. Testing with cURL

```bash
# 1. Public endpoint (no token needed)
curl http://localhost:8080/api/public/hello

# 2. Protected endpoint without token -> 401
curl -i http://localhost:8080/api/student/profile

# 3. Login as student
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"student\",\"password\":\"student123\"}"

# 4. Call student endpoint with student token -> 200
curl http://localhost:8080/api/student/profile \
  -H "Authorization: Bearer <STUDENT_TOKEN>"

# 5. Call admin endpoint with student token -> 403
curl -i http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer <STUDENT_TOKEN>"

# 6. Login as admin and call admin + student endpoints -> 200
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"

curl http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer <ADMIN_TOKEN>"
```

---

## 7. Testing with Postman

Import [postman/Assignment-7.postman_collection.json](postman/Assignment-7.postman_collection.json) into Postman.

The collection includes:
- `baseUrl`, `studentToken`, and `adminToken` collection variables.
- Login requests that automatically save `studentToken` and `adminToken` via Postman test scripts.
- Positive and negative test cases covering `200`, `401` (missing/invalid token & bad credentials), and `403` (STUDENT accessing ADMIN endpoint).
