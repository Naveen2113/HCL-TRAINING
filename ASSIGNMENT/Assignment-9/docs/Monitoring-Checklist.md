# Production Monitoring Checklist

This beginner-friendly guide explains what to monitor in production for a Spring Boot application and maps each check to the safe Spring Boot Actuator endpoints configured in **Assignment 9**.

---

## A. Availability

**Goal:** Know immediately whether the application and its dependencies are running and reachable.

- [ ] **Application health:** Check `GET /actuator/health` returns HTTP `200` with `"status": "UP"`.
- [ ] **Spring Boot Actuator health endpoint:** Configure external uptime checks (e.g., load balancer, Kubernetes liveness/readiness probes) against `/actuator/health`.
- [ ] **Application uptime:** Monitor `GET /actuator/metrics/process.uptime` to detect unexpected restarts or crash loops.
- [ ] **Database connectivity:** Verify the `db` component in `/actuator/health` stays `"UP"` (`"components": { "db": { "status": "UP" } }`).
- [ ] **Service availability:** Track synthetic endpoint probes and alert if consecutive health checks fail.

---

## B. Latency

**Goal:** Catch slow endpoints before users experience timeouts or poor responsiveness.

- [ ] **API response time:** Monitor `GET /actuator/metrics/http.server.requests` filtered by URI and HTTP method.
- [ ] **Average response time:** Track mean response duration over time (total time / request count).
- [ ] **Slow API requests:** Watch `MAX` latency and p95/p99 histogram buckets (enabled in `application.properties` via `management.metrics.distribution.percentiles-histogram.http.server.requests=true`).
- [ ] **Response time monitoring:** Compare current latency against a normal baseline during peak and off-peak hours.
- [ ] **Performance degradation:** Alert on sustained latency spikes (e.g., p95 > 500 ms for 5 minutes) and correlate slow requests using `correlationId` logs.

---

## C. Errors

**Goal:** Detect failing requests and unexpected application faults quickly.

- [ ] **HTTP 4xx errors:** Track client/validation error rate (e.g., `400 Bad Request`, `404 Not Found`) via `http.server.requests` tagged with `status`. Spikes often indicate broken clients or abuse.
- [ ] **HTTP 5xx errors:** Monitor server error rate (`500 Internal Server Error`) and alert immediately on sustained 5xx responses.
- [ ] **Application exceptions:** Track `ERROR` log entries emitted by `StudentService` and `GlobalExceptionHandler`.
- [ ] **Failed service requests:** Count failed repository/service operations (`ServiceOperationException`) and trace root causes with `X-Correlation-ID`.
- [ ] **Error log monitoring:** Ship logs to a centralized log platform with alerts for spikes in `ERROR` and unusual `WARN` counts.

---

## D. Resource Usage

**Goal:** Ensure the server has enough compute, memory, disk, threads, and database connections to stay stable.

- [ ] **CPU utilization:** Monitor `GET /actuator/metrics/system.cpu.usage` and `GET /actuator/metrics/process.cpu.usage`.
- [ ] **JVM heap memory:** Monitor `GET /actuator/metrics/jvm.memory.used` vs `jvm.memory.max` (watch for steady growth indicating a memory leak).
- [ ] **Garbage collection:** Track `GET /actuator/metrics/jvm.gc.pause` frequency and pause durations.
- [ ] **Disk usage:** Monitor `GET /actuator/metrics/disk.free` and `disk.total` (also covered by the `diskSpace` health indicator). Alert before disk fills up from logs or temp files.
- [ ] **Database connection pool:** Monitor HikariCP metrics such as `hikaricp.connections.active`, `hikaricp.connections.pending`, and `hikaricp.connections.timeout` to spot pool exhaustion.
- [ ] **Thread usage:** Monitor `GET /actuator/metrics/jvm.threads.live` and `jvm.threads.peak` to catch runaway threads or deadlocks.

---

## Safe Actuator Endpoints Configured in Assignment 9

| Endpoint | Exposed? | Purpose |
| :--- | :--- | :--- |
| `/actuator/health` | Yes | Overall application, database, and disk availability (`show-details=never`) |
| `/actuator/info` | Yes | Non-sensitive app metadata (`name`, `description`, `version`) |
| `/actuator/metrics` | Yes | List of safe JVM, HTTP, CPU, disk, and DB pool metrics |
| `/actuator/env` | **No** | Blocked — could expose secrets and environment variables |
| `/actuator/heapdump` | **No** | Blocked — could expose in-memory secrets and PII |
| `/actuator/threaddump` | **No** | Blocked — internal diagnostic dump |
| `/actuator/beans` | **No** | Blocked — exposes internal wiring |
| `/actuator/configprops` | **No** | Blocked — could expose configuration values |
| `/actuator/loggers` | **No** | Blocked — prevents unauthorized runtime log-level changes |
| `/actuator/shutdown` | **No** | Blocked — prevents remote shutdown |

> **Production note:** In production environments, protect `/actuator/metrics` and detailed health views behind authentication or an internal monitoring network rather than exposing them directly to the public internet.
