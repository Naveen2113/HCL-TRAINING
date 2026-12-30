# Assignment 9 Submission Summary — Logging and Monitoring

**Project Folder:** `ASSIGNMENT/Assignment-9`
**Stack:** Java 17 | Spring Boot 3.5.10 | Maven | SLF4J + Logback | Spring Boot Actuator | H2 | JUnit 5 + Mockito + MockMvc

---

## Requirements Checklist

1. **SLF4J Logging (with Logback)** — Implemented via `LoggerFactory.getLogger(...)` across startup, filter, controller, service, and global exception handler layers, configured with `src/main/resources/logback-spring.xml`.
2. **Appropriate Log Levels** — `INFO` (startup & key events), `DEBUG` (diagnostics), `WARN` (validation failures, missing records, invalid correlation IDs, unmapped routes), and `ERROR` (unexpected service failures, logged once per failure without duplicate layer logging).
3. **Request / Correlation Identifier (MDC)** — `CorrelationIdFilter` (`OncePerRequestFilter`) validates incoming `X-Correlation-ID` headers, generates UUIDs when missing/invalid, stores `correlationId` in SLF4J MDC, echoes it in the response header, and clears MDC in `finally`.
4. **Security & Log Sanitization** — `LogSanitizer` prevents CRLF log injection and provides redaction helpers. Passwords, JWTs, `Authorization` headers, API keys, raw request bodies, query strings, and personal names are excluded from logs. Error responses hide stack traces and internal exception details. Documented in [../docs/Logging-Security-Guidelines.md](../docs/Logging-Security-Guidelines.md).
5. **Production Monitoring Checklist & Actuator** — Safe Actuator exposure (`health`, `info`, `metrics`) with sensitive endpoints blocked (`env`, `beans`, `configprops`, `heapdump`, `threaddump`, `mappings`, `loggers`, `shutdown`, `conditions`) and `AppInfoContributor` providing non-sensitive app metadata. Checklists in [../docs/Monitoring-Checklist.md](../docs/Monitoring-Checklist.md) and [Production-Monitoring-Checklist.md](Production-Monitoring-Checklist.md).

---

## Verification Results

Command executed: `mvn -f Assignment-9/pom.xml -o test`
Build status: **`BUILD SUCCESS`**

| Test Class | Tests Run | Failures | Errors | Skipped |
| :--- | ---: | ---: | ---: | ---: |
| `StudentControllerTest` | 7 | 0 | 0 | 0 |
| `CorrelationIdFilterTest` | 4 | 0 | 0 | 0 |
| `StudentIntegrationTest` | 3 | 0 | 0 | 0 |
| `LogSanitizerTest` | 11 | 0 | 0 | 0 |
| `StudentServiceTest` | 22 | 0 | 0 | 0 |
| **Total** | **47** | **0** | **0** | **0** |

### Key Scenarios Verified
- Application starts and logs `INFO` startup messages.
- SLF4J + Logback formatting outputs `[correlationId=...]` cleanly.
- Missing `X-Correlation-ID` generates a UUID; valid header is propagated; invalid CRLF header is replaced and logs `WARN` without echoing untrusted text.
- `X-Correlation-ID` appears in HTTP response headers.
- MDC is cleared after every request, including when exceptions are thrown.
- Validation failures produce `WARN` logs and HTTP `400`; missing IDs produce `WARN` and HTTP `404`.
- Service failures produce `ERROR` logs once and return safe HTTP `500` JSON without stack traces or internal messages.
- Authorization tokens, passwords, and student names are not exposed in logs.
- `/actuator/health` (`status: UP`, `components.db.status: UP`), `/actuator/info`, and `/actuator/metrics` return HTTP `200`, while `/actuator/env`, `/actuator/heapdump`, `/actuator/beans`, `/actuator/configprops`, and `/actuator/threaddump` return HTTP `404`.

---

## Submission Artifacts

- [Sample-Sanitized-Logs.log](Sample-Sanitized-Logs.log) — Sanitized example log flow (startup, success, validation failure, invalid correlation ID, missing record, service failure).
- [Production-Monitoring-Checklist.md](Production-Monitoring-Checklist.md) — Production checklist covering Availability, Latency, Errors, and Resource Usage.
- [../docs/Logging-Security-Guidelines.md](../docs/Logging-Security-Guidelines.md) — Policy describing what must never be logged.
- [../docs/Monitoring-Checklist.md](../docs/Monitoring-Checklist.md) — Detailed monitoring reference mapped to Actuator endpoints.
- [../docs/Assignment-9-Explanation.md](../docs/Assignment-9-Explanation.md) — Design and implementation walkthrough.
- [../README.md](../README.md) — Beginner-friendly overview and run/test guide.
