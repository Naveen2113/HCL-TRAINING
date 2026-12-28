# Assignment 8 – Student Management Testing & Code Quality

A complete, standalone Spring Boot Maven project demonstrating **JUnit 5**, **Parameterized Testing**, **Mockito**, **MockMvc (`@WebMvcTest`)**, **Full Integration Testing (`@SpringBootTest` + H2)**, **JaCoCo Code Coverage**, and **Code Quality Analysis**.

## Technologies Used

- **Java 17**
- **Maven 3.9+**
- **Spring Boot 3.5.10** (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-test`)
- **H2 Database 2.3.232** (in-memory database for runtime and integration tests)
- **JUnit 5** (`@Test`, `@BeforeEach`, `@AfterEach`, `@ParameterizedTest`, `@CsvSource`)
- **Mockito 5.17.0** (`@Mock`, `@InjectMocks`, `@MockitoBean`, `when()`, `verify()`, `ArgumentCaptor`)
- **MockMvc** (`@WebMvcTest` and `@AutoConfigureMockMvc`)
- **JaCoCo 0.8.12** (code coverage reporting)

## Project Structure

```text
assignment-8/
├── .gitignore
├── pom.xml
├── README.md
├── ASSIGNMENT-8-REPORT.md
├── src/
│   ├── main/
│   │   ├── java/com/example/assignment8/
│   │   │   ├── Assignment8Application.java
│   │   │   ├── controller/
│   │   │   │   └── StudentController.java
│   │   │   ├── service/
│   │   │   │   └── StudentService.java
│   │   │   ├── repository/
│   │   │   │   └── StudentRepository.java
│   │   │   ├── model/
│   │   │   │   └── Student.java
│   │   │   └── exception/
│   │   │       └── StudentNotFoundException.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/assignment8/
│           ├── service/
│           │   └── StudentServiceTest.java
│           ├── controller/
│           │   └── StudentControllerTest.java
│           └── integration/
│               └── StudentIntegrationTest.java
└── target/
    └── site/
        └── jacoco/
            └── index.html
```

## Grading Rules

| Marks Range | Grade | Passing |
|---|---|---|
| 0 – 49 | F | No |
| 50 – 74 | C | Yes |
| 75 – 89 | B | Yes |
| 90 – 100 | A | Yes |

Marks outside `0–100` throw `IllegalArgumentException` and return HTTP `400 Bad Request`.

## REST API Endpoints

| Method | Endpoint | Success Status | Error Statuses |
|---|---|---|---|
| `POST` | `/api/students` | `201 Created` | `400 Bad Request` |
| `GET` | `/api/students` | `200 OK` | – |
| `GET` | `/api/students/{id}` | `200 OK` | `404 Not Found` |
| `PUT` | `/api/students/{id}` | `200 OK` | `400 Bad Request`, `404 Not Found` |
| `DELETE` | `/api/students/{id}` | `204 No Content` | `404 Not Found` |

## How to Run the Project

From inside the `assignment-8` folder:

```bash
cd assignment-8
mvn spring-boot:run
```

Or run the packaged JAR after `mvn verify`:

```bash
java -jar target/assignment-8-1.0.0.jar
```

The application starts on `http://localhost:8080`. The H2 web console is disabled by default (`spring.h2.console.enabled=false`).

## How to Execute Tests

Run all unit, parameterized, Mockito, MockMvc, and integration tests:

```bash
mvn clean test
```

Run the full build lifecycle including packaging and verification:

```bash
mvn verify
```

> **Note:** On OneDrive-synced Windows folders, `mvn clean` can occasionally fail if OneDrive marks `target/` as read-only. Clear it with `attrib -r "target" /s /d` before re-running `mvn clean test`. Also, `pom.xml` uses `maven-dependency-plugin:properties` and `maven-surefire-plugin` with `@{argLine} -javaagent:${org.mockito:mockito-core:jar}` so Mockito loads cleanly on JDK 17+ without dynamic self-attach warnings.

## How to Generate and View JaCoCo Coverage Reports

The JaCoCo `report` goal is bound to the `test` phase, so running `mvn clean test` or `mvn verify` automatically generates:

- HTML report: `target/site/jacoco/index.html`
- CSV summary: `target/site/jacoco/jacoco.csv`
- XML report: `target/site/jacoco/jacoco.xml`

Open `target/site/jacoco/index.html` in any web browser to inspect coverage class by class and line by line.
