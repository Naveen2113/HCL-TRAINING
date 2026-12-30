# Production Monitoring Checklist — Assignment 9 Submission

**Application:** `assignment-9` (Student Management REST API)
**Monitoring Stack:** Spring Boot Actuator (`/actuator/health`, `/actuator/info`, `/actuator/metrics`) + SLF4J/Logback with MDC `correlationId`

---

## A. Availability

- [ ] Application process is running and healthy (`GET /actuator/health` → HTTP `200`, `"status": "UP"`).
- [ ] Spring Boot Actuator health endpoint is wired to uptime probes / load balancer health checks.
- [ ] Application uptime (`process.uptime`) is tracked for unexpected restarts.
- [ ] Database connectivity indicator (`components.db.status`) is `"UP"`.
- [ ] Service availability alerts are enabled for consecutive health check failures.

## B. Latency

- [ ] API response times (`http.server.requests`) are collected per endpoint and method.
- [ ] Average (mean) response time is within acceptable SLA targets.
- [ ] Slow API requests (p95 / p99 and max latency) are monitored using histogram buckets.
- [ ] Response time dashboards compare live latency against normal baseline.
- [ ] Performance degradation alerts notify the team when latency spikes persist.

## C. Errors

- [ ] HTTP `4xx` error rates (validation errors, missing resources) are tracked.
- [ ] HTTP `5xx` error rates trigger immediate investigation alerts.
- [ ] Application exceptions are logged once at `ERROR` with `correlationId` and zero secret exposure.
- [ ] Failed service requests return safe generic messages without stack traces.
- [ ] Centralized error log monitoring alerts on spikes in `ERROR` and unusual `WARN` entries.

## D. Resource Usage

- [ ] CPU utilization (`system.cpu.usage`, `process.cpu.usage`) remains within healthy capacity.
- [ ] JVM heap memory (`jvm.memory.used` / `jvm.memory.max`) shows stable GC behavior without leaks.
- [ ] Garbage collection pause times (`jvm.gc.pause`) do not stall request handling.
- [ ] Disk usage (`disk.free` / `disk.total`) has sufficient headroom for rolling logs and app data.
- [ ] Database connection pool (`hikaricp.connections.active`, `pending`, `timeout`) is healthy.
- [ ] Thread usage (`jvm.threads.live`, `jvm.threads.peak`) stays stable without thread leaks.

---

## Security Confirmation

- [ ] Sensitive Actuator endpoints (`env`, `beans`, `configprops`, `heapdump`, `threaddump`, `loggers`, `shutdown`) are disabled/excluded.
- [ ] Health details are hidden from unauthenticated callers (`show-details=never`).
- [ ] Logs contain correlation IDs and safe identifiers only — no passwords, JWTs, API keys, or `Authorization` headers.
