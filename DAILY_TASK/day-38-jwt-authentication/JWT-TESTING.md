# Day 38 — JWT Testing Guide

## 1. Starting With Required Environment Variables

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = "base64:" + [Convert]::ToBase64String($bytes)
mvn spring-boot:run
```

## 2. Postman Verification Checklist

| # | Scenario | Request | Expected |
| --- | --- | --- | --- |
| 1 | Register Alice & Bob | `POST /auth/register` | `201 Created`, role forced to `USER` |
| 2 | Valid login | `POST /auth/login` | `200 OK`, `expiresIn: 300`, JWT + refresh token |
| 3 | Invalid login | `POST /auth/login` (wrong password) | `401 Unauthorized` JSON |
| 4 | Valid JWT on protected route | `GET /api/books` + `Bearer <token>` | `200 OK` |
| 5 | Missing token | `GET /api/books` | `401 Unauthorized` |
| 6 | Tampered payload JWT | `GET /api/books` + modified payload | `401 Unauthorized` (`Invalid or tampered access token.`) |
| 7 | Expired JWT (> 5 min) | `GET /api/books` + expired token | `401 Unauthorized` (`Access token has expired.`) |
| 8 | Refresh rotation | `POST /auth/refresh` with `refresh1` | `200 OK`, new `accessToken` & `refresh2` |
| 9 | Revoked refresh replay | `POST /auth/refresh` with `refresh1` | `401 Unauthorized` + all active sessions revoked |
| 10 | Logout | `POST /auth/logout` + `Bearer` + `refresh` | `204 No Content`; old access & refresh both return `401` |
| 11 | IDOR check | Bob calls `GET /api/borrows/{aliceId}` or returns Alice's loan | `403 Forbidden`; ADMIN gets `200 OK` |

Automated equivalents are implemented in `JwtServiceUnitTest`, `AuthServiceUnitTest`, `BorrowServiceUnitTest`, and `SecurityAndJwtIntegrationTest` under [`../day-40-junit-5/`](../day-40-junit-5/).
