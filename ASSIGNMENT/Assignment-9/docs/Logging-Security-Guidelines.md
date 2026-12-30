# Logging Security Guidelines — What Must Never Be Logged

This guide explains how logs are kept useful for troubleshooting while protecting credentials, secrets, tokens, and personal information in the **Assignment 9** Spring Boot application.

---

## 1. Golden Rule

> **If data would cause harm if pasted into a shared Slack channel or leaked in a log aggregator, it must NEVER be written to logs — not even at `DEBUG` or `TRACE` level.**

---

## 2. Information That Must Never Be Logged

| Category | Examples | Risk if Logged |
| :--- | :--- | :--- |
| **Passwords & Credentials** | Plaintext passwords, password reset tokens, database passwords, hashed password strings | Account takeover and unauthorized database access |
| **JWT & Session Tokens** | Access tokens, refresh tokens, session IDs, cookies (`Set-Cookie`, `Cookie`) | Session hijacking and impersonation |
| **Authorization Headers** | `Authorization: Bearer ...`, `Basic ...` headers | Direct replay of authenticated API calls |
| **API Keys & Secrets** | Cloud keys, third-party API keys, webhook secrets, JWT signing keys, client secrets | Abuse of external services and privilege escalation |
| **Unnecessary PII** | Email addresses, phone numbers, home addresses, SSNs/ID numbers, full names when IDs suffice | Privacy violations (GDPR, DPDP, etc.) and identity theft |
| **Raw Request Bodies** | Entire JSON payloads on login/registration/update endpoints | Accidental logging of passwords, tokens, or personal fields |
| **Internal Infrastructure Secrets** | Connection strings with passwords, private certificates, environment variables (`/actuator/env`) | Exposure of internal system credentials and topology |
| **Untrusted Input Without Sanitization** | Raw HTTP headers containing `\r` or `\n` newlines | Log injection / log forging attacks |

---

## 3. Safe Logging Practices Used in Assignment 9

1. **Use safe identifiers instead of personal details**
   - Unsafe: `logger.info("Created student: {}", studentRequestBody);`
   - Safe: `logger.info("Student created successfully: studentId={}, grade={}", saved.getId(), saved.getGrade());`

2. **Override `toString()` safely**
   - `Student.toString()` returns only `Student{id=..., grade='...'}`, preventing accidental leakage of names if an entity is ever formatted into a message.

3. **Never log headers or raw request bodies**
   - `CorrelationIdFilter` logs only the HTTP method, URI path (not query string, which can carry tokens), status code, and duration in milliseconds.
   - `GlobalExceptionHandler` logs malformed JSON errors without printing the request body.

4. **Validate and sanitize untrusted correlation IDs**
   - `LogSanitizer.isValidCorrelationId(...)` accepts only `^[A-Za-z0-9._-]+$` up to 64 characters.
   - If an invalid header arrives (for example, containing `\r\n` log-forging characters), a new UUID is generated and a `WARN` is logged **without echoing the untrusted header value**.
   - `LogSanitizer.sanitizeForLog(...)` strips control characters and truncates overly long strings.
   - `LogSanitizer.redact(...)` converts sensitive values to `[REDACTED]` or `[EMPTY]` when a presence indicator is ever needed.

5. **Protect API clients from internal exception details**
   - `application.properties` disables Spring Boot's default error leaks:
     - `server.error.include-stacktrace=never`
     - `server.error.include-message=never`
     - `server.error.include-binding-errors=never`
     - `server.error.include-exception=false`
   - `StudentService` catches unexpected runtime/persistence failures, logs them once at `ERROR`, and throws `ServiceOperationException` with a safe generic message.
   - `GlobalExceptionHandler` returns `ApiErrorResponse` containing only `timestamp`, `status`, safe `error` text, and `correlationId`.

6. **Lock down Spring Boot Actuator**
   - Only `health`, `info`, and `metrics` are exposed.
   - Sensitive endpoints (`env`, `beans`, `configprops`, `heapdump`, `threaddump`, `mappings`, `loggers`, `shutdown`, `conditions`) are excluded and disabled.
   - `management.endpoint.health.show-details=never` and `management.info.env.enabled=false` prevent exposing internal paths or environment properties.

7. **Handle exception logging once per failure**
   - Prevents duplicate noisy stack traces across controller, service, and advice layers.
   - Avoids exposing raw exception messages to API clients because driver/library exceptions can sometimes embed sensitive parameters.

---

## 4. Pre-Commit / Code Review Checklist

- [ ] No `System.out.println` or `e.printStackTrace()` calls remain.
- [ ] No `password`, `token`, `secret`, `apiKey`, or `Authorization` header values are passed to any logger.
- [ ] No raw HTTP request/response bodies or query strings are logged.
- [ ] `DEBUG` statements are checked for accidental PII or credential exposure.
- [ ] All untrusted input written to logs is validated or passed through `LogSanitizer.sanitizeForLog(...)`.
- [ ] API error responses return safe messages with `correlationId` and zero stack traces.
- [ ] Sample logs committed to documentation use fictional, sanitized data only.
