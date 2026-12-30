# Day 38 — JWT Authentication Flow & Architecture

## 1. Key Properties

- **Algorithm:** HS256 (`Jwts.SIG.HS256`), key loaded from `JWT_SECRET` environment variable (≥ 32 bytes / 256 bits enforced at startup).
- **Access Token Lifetime:** Exactly **5 minutes** (`300,000 ms`, returned as `expiresIn: 300`).
- **Refresh Token Lifetime:** **7 days** (`604,800,000 ms`), stored only as a **SHA-256 hex digest** in `refresh_tokens`.
- **Rotation & Reuse Detection:** Every `POST /auth/refresh` revokes the used token and issues a fresh pair. Replaying a revoked refresh token immediately revokes **all** active refresh tokens for that user.
- **Logout Revocation:** `POST /auth/logout` revokes the refresh token AND inserts the access token's `jti` into `revoked_access_tokens` until natural expiry (max 5 min).

## 2. JWT Structure (`header.payload.signature`)

```json
// Header
{ "alg": "HS256", "typ": "JWT" }

// Payload
{
  "jti": "9a71c7c2-43d9-4c5c-8c1c-1b0b4f2b8210",
  "sub": "alice",
  "iss": "books-api",
  "iat": 1798620000,
  "exp": 1798620300,
  "uid": 2,
  "roles": ["ROLE_USER"]
}
```

## 3. Sequence Diagram (Mermaid)

```mermaid
sequenceDiagram
    actor Client
    participant Filter as JwtAuthenticationFilter
    participant Auth as AuthController / AuthService
    participant DB as DB (users / refresh_tokens / revoked_access_tokens)
    participant API as Protected Controller

    Client->>Auth: POST /auth/login {username, password}
    Auth->>DB: Verify BCrypt passwordHash
    Auth->>Auth: Sign HS256 JWT (exp = +5m, jti = UUID)
    Auth->>DB: Save SHA-256(refreshToken)
    Auth-->>Client: 200 {accessToken, expiresIn: 300, refreshToken}

    Client->>Filter: GET /api/books (Bearer accessToken)
    Filter->>Filter: Verify HS256 signature, issuer, exp, claims
    Filter->>DB: Check revoked_access_tokens.existsByJti(jti)
    Filter->>DB: Load UserDetails & confirm enabled
    Filter->>API: Forward authenticated request
    API-->>Client: 200 OK

    Client->>Auth: POST /auth/refresh {refreshToken}
    Auth->>DB: Find by SHA-256(refreshToken)
    alt Valid & unused
        Auth->>DB: Revoke old token & save replacement hash
        Auth-->>Client: 200 {newAccessToken, expiresIn: 300, newRefreshToken}
    else Revoked (replay detected)
        Auth->>DB: Revoke ALL active refresh tokens for user
        Auth-->>Client: 401 Unauthorized
    end

    Client->>Auth: POST /auth/logout {refreshToken} + Bearer accessToken
    Auth->>DB: Revoke refresh token + add jti to revoked_access_tokens
    Auth-->>Client: 204 No Content

    Client->>Filter: GET /api/books (logged-out Bearer accessToken)
    Filter->>DB: jti found in revoked_access_tokens
    Filter-->>Client: 401 Unauthorized ("Access token has been revoked.")
```

## 4. Access-Token Behavior After Logout
Even though JWTs are signed and stateless, adding the logged-out token's `jti` to `revoked_access_tokens` guarantees **immediate invalidation** after logout until its natural 5-minute expiry passes. Expired rows are purged on logout via `deleteExpired(now)`.

## 5. IDOR Ownership Enforcement
- `BorrowRecord` records the authenticated owner's `user_id` FK.
- `GET /api/borrows/my` returns only the caller's borrow history.
- `GET /api/borrows/{id}` and `POST /api/books/{id}/returns` verify `owner.id == principal.id` or `ROLE_ADMIN`, otherwise throw `AccessDeniedException` (`403 Forbidden`).
- `GET /api/books/{id}/borrows` is restricted strictly to `ROLE_ADMIN`.
