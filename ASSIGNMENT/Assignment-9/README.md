# Assignment 9 — Logging and Monitoring

A beginner-friendly Spring Boot 3.5.10 (Java 17, Maven) project demonstrating structured **SLF4J + Logback** logging, proper **log levels**, **correlation IDs with MDC**, **security/log sanitization**, and safe **Spring Boot Actuator** production monitoring.

This project reuses the Student Management REST API architecture from `assignment-8` inside a new standalone `Assignment-9/` directory without modifying any previous assignment.

---

## Assignment Objective

Build observable, secure, production-ready logging and basic monitoring practices into a Spring Boot REST API so that:
- Requests can be traced end-to-end across logs.
- Logs use appropriate severity levels without noise or duplication.
- Credentials, tokens, and unnecessary personal data are never exposed.
- Operational health, latency, errors, and resource usage can be monitored safely.

---

## Key Concepts (Beginner Guide)

- **What is SLF4J?**
  Simple Logging Facade for Java — a standard logging API (`Logger`, `LoggerFactory`) that decouples your Java code from any specific logging engine.
- **What is Logback?**
  The default logging implementation bundled with Spring Boot. It reads `logback-spring.xml` to decide *where* logs go (console, rolling file), *how* they look (pattern), and *which levels* are enabled.
- **What are log levels?**
  Severity labels that help filter noise:
  - `INFO` — Startup and important normal events.
  - `DEBUG` — Detailed diagnostic info helpful during development.
  - `WARN` — Validation failures, missing records, or recoverable unexpected situations.
  - `ERROR` — Unexpected service/infrastructure failures requiring attention.
- **Why are correlation IDs important?**
  When hundreds of requests run simultaneously, their log lines interleave. A correlation ID (`X-Correlation-ID` + SLF4J `MDC`) tags every log line belonging to the same request so you can trace a single call from entry to error/completion in seconds.
- **How is sensitive information protected?**
  Passwords, JWTs, `Authorization` headers, API keys, raw request bodies, and unnecessary personal details are never logged. Untrusted headers are validated to block CRLF log injection, and API error responses never include internal stack traces.
- **What does Spring Boot Actuator do?**
  Adds built-in operational endpoints such as `/actuator/health`, `/actuator/info`, and `/actuator/metrics` so monitoring tools can check uptime, database connectivity, latency, errors, CPU, JVM memory, disk space, and threads.
- **What is production monitoring?**
  Continuously observing a running app across four core pillars — **Availability**, **Latency**, **Errors**, and **Resource Usage** — so issues are detected early.

---

## How the Five Assignment Requirements Are Implemented

| Requirement | Implementation |
| :--- | :--- |
| **1. SLF4J + Logback Logging** | `LoggerFactory.getLogger(...)` in `Assignment9Application`, `CorrelationIdFilter`, `StudentController`, `StudentService`, and `GlobalExceptionHandler`; configured in `src/main/resources/logback-spring.xml`. |
| **2. Appropriate Log Levels** | `INFO` for startup and successful CRUD actions, `DEBUG` for diagnostics, `WARN` for validation/missing-record issues, `ERROR` once for unexpected service failures (no duplicate layer logging). |
| **3. Correlation ID (MDC)** | `CorrelationIdFilter` (`OncePerRequestFilter`) validates incoming `X-Correlation-ID` or generates a UUID, stores it in MDC (`correlationId`), sets the response header, and clears MDC in `finally`. Log pattern includes `[correlationId=%X{correlationId:-none}]`. |
| **4. Security & Log Sanitization** | `LogSanitizer` validates headers, strips CR/LF control characters, and provides `redact(...)`. No passwords/tokens/headers/request bodies/names are logged. `server.error.include-*` disabled and safe `ApiErrorResponse` returned. Policy in [docs/Logging-Security-Guidelines.md](docs/Logging-Security-Guidelines.md). |
| **5. Production Monitoring Checklist** | Safe Actuator endpoints (`health`, `info`, `metrics`) exposed while sensitive endpoints are disabled/excluded. Guides in [docs/Monitoring-Checklist.md](docs/Monitoring-Checklist.md) and [submission/Production-Monitoring-Checklist.md](submission/Production-Monitoring-Checklist.md). |

---

## Folder Structure

```text
Assignment-9/
|-- src/
|   |-- main/
|   |   |-- java/com/example/assignment9/
|   |   |   |-- Assignment9Application.java
|   |   |   |-- config/AppInfoContributor.java
|   |   |   |-- controller/StudentController.java
|   |   |   |-- dto/ApiErrorResponse.java
|   |   |   |-- exception/
|   |   |   |   |-- GlobalExceptionHandler.java
|   |   |   |   |-- ServiceOperationException.java
|   |   |   |   |-- StudentNotFoundException.java
|   |   |   |-- filter/CorrelationIdFilter.java
|   |   |   |-- logging/LogSanitizer.java
|   |   |   |-- model/Student.java
|   |   |   |-- repository/StudentRepository.java
|   |   |   |-- service/StudentService.java
|   |   |-- resources/
|   |       |-- application.properties
|   |       |-- logback-spring.xml
|   |-- test/
|       |-- java/com/example/assignment9/
|           |-- controller/StudentControllerTest.java
|           |-- filter/CorrelationIdFilterTest.java
|           |-- integration/StudentIntegrationTest.java
|           |-- logging/LogSanitizerTest.java
|           |-- service/StudentServiceTest.java
|-- docs/
|   |-- Assignment-9-Explanation.md
|   |-- Logging-Security-Guidelines.md
|   |-- Monitoring-Checklist.md
|-- submission/
|   |-- Assignment-9-Submission.md
|   |-- Production-Monitoring-Checklist.md
|   |-- Sample-Sanitized-Logs.log
|-- pom.xml
|-- README.md
```

---

## How to Run the Application

From the `Assignment-9` directory:

```bash
mvn spring-boot:run
```

Enable `DEBUG` logs locally during development:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## How to Run Tests

```bash
mvn test
```

## Sample Requests & Monitoring Endpoints

1. **Health check:**
   `GET http://localhost:8080/actuator/health`
2. **Application info:**
   `GET http://localhost:8080/actuator/info`
3. **Available metrics:**
   `GET http://localhost:8080/actuator/metrics`
   (e.g., `/actuator/metrics/http.server.requests`, `/actuator/metrics/jvm.memory.used`, `/actuator/metrics/system.cpu.usage`)
4. **Create a student with a correlation ID:**
   ```bash
   curl -i -X POST http://localhost:8080/api/students \
     -H "Content-Type: application/json" \
     -H "X-Correlation-ID: demo-req-001" \
     -d '{"name":"Priya","marks":91}'
   ```
   The response includes `X-Correlation-ID: demo-req-001`, and every log line for that request includes `[correlationId=demo-req-001]`.

5. **Confirm sensitive Actuator endpoints are blocked (HTTP 404):**
   `GET http://localhost:8080/actuator/env`
   `GET http://localhost:8080/actuator/heapdump`

---

## Documentation & Submission Files

- [docs/Assignment-9-Explanation.md](docs/Assignment-9-Explanation.md)
- [docs/Logging-Security-Guidelines.md](docs/Logging-Security-Guidelines.md)
- [docs/Monitoring-Checklist.md](docs/Monitoring-Checklist.md)
- [submission/Sample-Sanitized-Logs.log](submission/Sample-Sanitized-Logs.log)
- [submission/Production-Monitoring-Checklist.md](submission/Production-Monitoring-Checklist.md)
- [submission/Assignment-9-Submission.md](submission/Assignment-9-Submission.md)
