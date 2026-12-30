# Assignment 9 — Implementation Explanation

This document explains how each of the five **Assignment 9** requirements is designed and implemented inside `Assignment-9/`.

---

## Base Architecture Reused

Assignment 9 reuses the Spring Boot 3.5.10 + Java 17 + Maven + Spring Data JPA + H2 Student Management application architecture from `assignment-8`, without modifying any existing assignment folders.

Key packages added or enhanced:

- `com.example.assignment9.Assignment9Application` — startup lifecycle logging (`INFO`).
- `com.example.assignment9.config.AppInfoContributor` — exposes strictly non-sensitive metadata on `/actuator/info`.
- `com.example.assignment9.filter.CorrelationIdFilter` — `OncePerRequestFilter` managing `X-Correlation-ID` and SLF4J MDC.
- `com.example.assignment9.logging.LogSanitizer` — correlation ID validation, control-character sanitization, and redaction helpers.
- `com.example.assignment9.controller.StudentController` — REST layer with safe request logging.
- `com.example.assignment9.service.StudentService` — business logic with `INFO`, `DEBUG`, `WARN`, and `ERROR` logging and single-layer failure wrapping.
- `com.example.assignment9.exception.ServiceOperationException` — safe wrapper for unexpected backend/service failures.
- `com.example.assignment9.exception.GlobalExceptionHandler` — centralized error mapping returning `ApiErrorResponse` with `correlationId` and zero stack traces.
- `com.example.assignment9.dto.ApiErrorResponse` — safe error response record.

---

## Requirement 1: SLF4J Logging (with Logback)

- Spring Boot's default logging starter (`spring-boot-starter-logging`) provides **SLF4J** as the logging facade and **Logback** as the implementation.
- Loggers are declared consistently with `LoggerFactory`:
  ```java
  private static final Logger logger = LoggerFactory.getLogger(StudentService.class);
  ```
- Logging is present in startup (`Assignment9Application`), filter (`CorrelationIdFilter`), controller (`StudentController`), service (`StudentService`), and global exception handling (`GlobalExceptionHandler`).
- `src/main/resources/logback-spring.xml` defines:
  - A standardized console appender (`CONSOLE`).
  - A rolling file appender (`FILE`) writing to `logs/assignment-9.log` outside the `test` profile (10 MB per file, 7 days history, 100 MB cap).
  - Profile-based log levels (`DEBUG` for `com.example.assignment9` in `dev`, `INFO` otherwise).
- No `System.out.println` statements are used anywhere in application code.

---

## Requirement 2: Appropriate Log Levels

| Event Type | Level | Where Logged |
| :--- | :--- | :--- |
| Application startup | `INFO` | `Assignment9Application.logApplicationStartup()` |
| Important lifecycle/business events (CRUD success, incoming API action) | `INFO` | `StudentController`, `StudentService` |
| Diagnostic details (grade calculation, request start/duration, lookup trace) | `DEBUG` | `CorrelationIdFilter`, `StudentController`, `StudentService` |
| Validation failures (invalid marks, null/blank student, unreadable JSON, invalid header, missing ID) | `WARN` | `StudentService`, `CorrelationIdFilter`, `GlobalExceptionHandler` |
| Unexpected service/persistence failures | `ERROR` | `StudentService` (wrapped in `ServiceOperationException`), `GlobalExceptionHandler` (fallback) |

### Avoiding Duplicate Logging
- `StudentService` logs `WARN` for `IllegalArgumentException` and `StudentNotFoundException`, and logs `ERROR` **once** when wrapping unexpected failures into `ServiceOperationException`.
- `GlobalExceptionHandler` converts those already-logged exceptions into safe HTTP responses (`400`, `404`, `500`) **without re-logging them**.
- Framework-level errors that never enter `StudentService` (malformed JSON, type mismatch, bean validation, missing routes/disabled endpoints via `NoResourceFoundException`, unexpected controller exception) are logged once by `GlobalExceptionHandler`.

---

## Requirement 3: Request / Correlation Identifier (MDC)

- `CorrelationIdFilter` extends `OncePerRequestFilter` and runs at `Ordered.HIGHEST_PRECEDENCE`.
- On every incoming HTTP request:
  1. Reads `X-Correlation-ID`.
  2. Validates it via `LogSanitizer.isValidCorrelationId(...)` (`^[A-Za-z0-9._-]+$`, max 64 chars).
  3. Uses the incoming value when valid; otherwise generates a random `UUID`.
  4. Stores it in SLF4J MDC under key `correlationId`.
  5. Echoes it in the HTTP response header `X-Correlation-ID`.
  6. Executes the rest of the filter chain inside a `try` block.
  7. Removes `correlationId` from MDC in the `finally` block so pooled servlet threads never leak an old request's ID.
- Logback's pattern embeds the correlation ID automatically:
  ```xml
  %d{yyyy-MM-dd HH:mm:ss.SSS} %-5level [correlationId=%X{correlationId:-none}] %logger{0} - %msg%n
  ```
- Logs emitted outside an HTTP request (such as startup) display `[correlationId=none]`.

---

## Requirement 4: Security and Log Sanitization

- Full policy documented in [Logging-Security-Guidelines.md](Logging-Security-Guidelines.md).
- Request bodies, query strings, `Authorization` headers, passwords, JWTs, and API keys are never logged.
- `StudentService` logs safe identifiers (`studentId`, `grade`) instead of personal names or full entities.
- `Student.toString()` omits personal `name`.
- `LogSanitizer` prevents CRLF log injection and provides safe redaction.
- API error responses never expose internal stack traces, SQL errors, or exception class names (`server.error.include-stacktrace=never`, `server.error.include-message=never`, safe `ApiErrorResponse`).

---

## Requirement 5: Production Monitoring Checklist & Actuator

- Detailed checklist: [Monitoring-Checklist.md](Monitoring-Checklist.md).
- Printable sign-off checklist: [../submission/Production-Monitoring-Checklist.md](../submission/Production-Monitoring-Checklist.md).
- `spring-boot-starter-actuator` is configured safely in `application.properties`:
  - Exposed: `health`, `info`, `metrics`.
  - Excluded/disabled: `env`, `beans`, `configprops`, `heapdump`, `threaddump`, `mappings`, `loggers`, `shutdown`, `conditions`.
  - `management.info.env.enabled=false`, with safe non-sensitive app metadata contributed explicitly by `AppInfoContributor`.
  - `management.endpoint.health.show-components=always` and `show-details=never` so availability of `db` and `diskSpace` is visible without leaking internal details.
  - `management.metrics.distribution.percentiles-histogram.http.server.requests=true` enables latency percentile monitoring.
