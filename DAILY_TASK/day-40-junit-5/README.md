# Books API — Days 36 to 40 (Separate Daily Folders)

Days 36–40 are organized as **five separate sibling folders** alongside `day-35-project-build-day/` inside `DAILY_TASK/`, with **zero duplicate Java files**.

`day-40-junit-5/pom.xml` serves as the cumulative Maven build root (just as `day-35-project-build-day/pom.xml` served Days 30–35). Using built-in `maven-compiler-plugin` include/exclude rules, it compiles directly from:
- `../day-37-authentication-authorization/*.java`
- `../day-38-jwt-authentication/*.java`
- `./*.java` (excluding `*Test.java` for main compile, including `*Test.java` for test compile)
- `./src/main/java/**/*.java` and `./src/test/java/**/*.java`

`../day-39-ai-integration-security/` is explicitly **excluded** from compilation so intentional flaw examples never enter the application.

## Folder Structure

```text
DAILY_TASK/
├── day-35-project-build-day/              # Untouched Day 35 baseline
├── day-36-sprint-3-review/                # SPRINT-3-REVIEW.md
├── day-37-authentication-authorization/   # SecurityConfig, User/Role, RBAC, 401/403 handlers, AdminController, SECURITY-TESTING.md
├── day-38-jwt-authentication/             # JwtService, Filter, AuthController/Service, RefreshToken, RevokedAccessToken, DTOs, IDOR Borrow classes, JWT-AUTH-FLOW.md, JWT-TESTING.md
├── day-39-ai-integration-security/        # Isolated security-flaw-hunt/ examples, AI-SECURITY-FLAW-HUNT.md, AI-USAGE.md
└── day-40-junit-5/                        # pom.xml, README.md, .env.example, FeeCalculator/Strategies, all JUnit 5/Mockito/Integration tests, JUNIT-TEST-REPORT.md, shared base src/ & Flyway V1–V4
```

## How to Run the Tests

```powershell
cd day-40-junit-5
mvn test
```

## How to Run the Application

```powershell
cd day-40-junit-5

# Required: generate a strong 256-bit JWT secret (never hard-code secrets)
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = "base64:" + [Convert]::ToBase64String($bytes)

# Optional dev demo accounts (passwords read only from env vars; leave blank in prod)
$env:DEMO_USER_PASSWORD = "ChangeMeUser@123"
$env:DEMO_ADMIN_PASSWORD = "ChangeMeAdmin@123"

mvn spring-boot:run
```

## Swagger UI & OpenAPI URLs

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **H2 Console (dev profile only):** `http://localhost:8080/h2-console`
