# Assignment 8 Report – JUnit 5, Mockito, Integration Testing, and Code Quality

## 1. Assignment Objective

Build an independent, runnable Spring Boot Student Management application inside `assignment-8/` and verify its correctness, API contract, persistence integration, test coverage, and code quality using:

- JUnit 5 unit tests (Arrange–Act–Assert pattern)
- Parameterized boundary testing (`@ParameterizedTest` + `@CsvSource`)
- Mockito unit testing (`@Mock`, `@InjectMocks`, `when()`, `verify()`, `ArgumentCaptor`)
- Web-layer testing (`@WebMvcTest`, `MockMvc`, `@MockitoBean`)
- Full Spring Boot integration testing (`@SpringBootTest` + in-memory H2 database)
- JaCoCo code coverage reporting
- Code quality review (SonarQube availability check + manual static review)

---

## 2. JUnit 5 Implementation

File: `src/test/java/com/example/assignment8/service/StudentServiceTest.java`

Features implemented:
- `@ExtendWith(MockitoExtension.class)` for JUnit 5 + Mockito integration.
- `@BeforeEach` initializes a reusable `sampleStudent` fixture (`id=1`, `name="Alice"`, `marks=85`, `grade="B"`).
- `@AfterEach` resets `sampleStudent = null` for clean teardown.
- Assertions used:
  - `assertEquals()` for grade calculations, exception messages, captured student values, and list sizes.
  - `assertTrue()` for `isPassing(50)` and error message checks.
  - `assertFalse()` for `isPassing(49)`.
  - `assertThrows()` for `null` student, `null` name, blank name, invalid marks, and missing student IDs.
- Every test follows **Arrange – Act – Assert** structure with descriptive `@DisplayName` annotations.

---

## 3. Parameterized Testing Results

Implemented in `StudentServiceTest` using `@ParameterizedTest` and `@CsvSource`.

### Valid Boundary Marks

| Marks | Expected Grade | Actual Grade | Status |
|---|---|---|---|
| 0 | F | F | PASS |
| 49 | F | F | PASS |
| 50 | C | C | PASS |
| 74 | C | C | PASS |
| 75 | B | B | PASS |
| 89 | B | B | PASS |
| 90 | A | A | PASS |
| 100 | A | A | PASS |

### Invalid Boundary Marks

| Marks | Expected Outcome | Actual Outcome | Status |
|---|---|---|---|
| -1 | `IllegalArgumentException` | `IllegalArgumentException` | PASS |
| 101 | `IllegalArgumentException` | `IllegalArgumentException` | PASS |

---

## 4. Mockito Implementation

Implemented in `StudentServiceTest`:
- `@Mock private StudentRepository studentRepository;`
- `@InjectMocks private StudentService studentService;`
- Stubbing with `when(...).thenReturn(...)` and `when(...).thenAnswer(...)`.
- Interaction verification with `verify(studentRepository, times(1))` and `verify(studentRepository, never())`.
- `ArgumentCaptor<Student>` captures the saved `Student` in both `addStudent` and `updateStudent` tests to assert trimmed names, marks, and computed grades.

Scenarios tested:
- Creating a student (`addStudent`) with whitespace trimming, ID reset (`setId(null)` so `POST` cannot accidentally update an existing row), and grade calculation.
- Creating a student when an existing ID (`99L`) is supplied in the payload (verifies `ArgumentCaptor` captures `id == null`).
- Finding an existing student (`findStudentById`).
- Handling student not found (`findStudentById` throws `StudentNotFoundException`).
- Listing all students (`getAllStudents`).
- Updating an existing student (`updateStudent`) with grade recalculation.
- Updating a missing student (throws `StudentNotFoundException`, verifies `save()` is never called).
- Deleting an existing student (`existsById` → `true`, verifies `deleteById()` called once).
- Deleting a missing student (`existsById` → `false`, throws `StudentNotFoundException`, verifies `deleteById()` never called).

---

## 5. MockMvc Testing Results

File: `src/test/java/com/example/assignment8/controller/StudentControllerTest.java`

- Uses `@WebMvcTest(StudentController.class)`, `MockMvc`, and `@MockitoBean` (the Spring Boot 3.5 replacement for deprecated `@MockBean`).
- All **10 tests passed** (`0 failures`, `0 errors`, `0 skipped`).

| Endpoint | Scenario | Expected Status | JSON Verification | Result |
|---|---|---|---|---|
| `POST /api/students` | Valid student | `201 Created` | `$.id`, `$.name`, `$.marks`, `$.grade` | PASS |
| `POST /api/students` | Invalid marks (`105`) | `400 Bad Request` | `$.error` | PASS |
| `GET /api/students` | List students | `200 OK` | `$.length()`, `$[0]`, `$[1]` | PASS |
| `GET /api/students/{id}` | Existing ID | `200 OK` | `$.id`, `$.name`, `$.marks`, `$.grade` | PASS |
| `GET /api/students/{id}` | Missing ID | `404 Not Found` | `$.error` | PASS |
| `PUT /api/students/{id}` | Valid update | `200 OK` | `$.id`, `$.name`, `$.marks`, `$.grade` | PASS |
| `PUT /api/students/{id}` | Invalid marks (`-5`) | `400 Bad Request` | `$.error` | PASS |
| `PUT /api/students/{id}` | Missing ID | `404 Not Found` | `$.error` | PASS |
| `DELETE /api/students/{id}` | Existing ID | `204 No Content` | Empty body | PASS |
| `DELETE /api/students/{id}` | Missing ID | `404 Not Found` | `$.error` | PASS |

---

## 6. Integration Testing Results

File: `src/test/java/com/example/assignment8/integration/StudentIntegrationTest.java`

- Uses `@SpringBootTest` and `@AutoConfigureMockMvc` with the real Spring Data JPA repository and in-memory H2 database (`jdbc:h2:mem:studentdb;DB_CLOSE_DELAY=-1`).
- `@BeforeEach` calls `studentRepository.deleteAll()` to keep tests independent.
- All **3 tests passed** (`0 failures`, `0 errors`, `0 skipped`):
  1. Full CRUD lifecycle: `POST` creates and computes grade `A` in H2 → `GET /api/students` returns 1 record → `GET /api/students/{id}` returns persisted student → `PUT` updates name/marks and recalculates grade `C` → `DELETE` removes record → subsequent `GET` returns `404` and repository count is `0`.
  2. Invalid marks `POST` (`101`) returns `400 Bad Request` and persists `0` records.
  3. `GET`, `PUT`, and `DELETE` on missing ID `999` each return `404 Not Found` with JSON error message.

---

## 7. Code Coverage (JaCoCo)

Report location: `target/site/jacoco/index.html` (source data: `target/site/jacoco/jacoco.csv` and `jacoco.xml`, JaCoCo `0.8.12`).

### Actual Coverage Percentages (Project Total)

| Metric | Covered | Missed | Total | Coverage % |
|---|---:|---:|---:|---:|
| Instruction | 280 | 5 | 285 | **98.25%** |
| Branch | 20 | 0 | 20 | **100.00%** |
| Line | 83 | 2 | 85 | **97.65%** |
| Complexity | 43 | 1 | 44 | **97.73%** |
| Method | 33 | 1 | 34 | **97.06%** |
| Class | 5 | 0 | 5 | **100.00%** |

### Per-Class Breakdown

| Class | Instruction | Branch | Line | Complexity | Method |
|---|---:|---:|---:|---:|---:|
| `Assignment8Application` | 3/8 (37.50%) | n/a | 1/3 (33.33%) | 1/2 (50.00%) | 1/2 (50.00%) |
| `Student` | 55/55 (100.00%) | n/a | 24/24 (100.00%) | 11/11 (100.00%) | 11/11 (100.00%) |
| `StudentNotFoundException` | 9/9 (100.00%) | n/a | 4/4 (100.00%) | 2/2 (100.00%) | 2/2 (100.00%) |
| `StudentController` | 57/57 (100.00%) | n/a | 14/14 (100.00%) | 8/8 (100.00%) | 8/8 (100.00%) |
| `StudentService` | 156/156 (100.00%) | 20/20 (100.00%) | 40/40 (100.00%) | 21/21 (100.00%) | 11/11 (100.00%) |

*Note:* The only uncovered lines in the entire project are the 2 lines inside `Assignment8Application.main(String[] args)` (`SpringApplication.run(...)`), which is not invoked directly by unit or `@SpringBootTest` tests. `StudentRepository` is a Spring Data JPA interface with no concrete class bytecode in the bundle.

### Code Coverage Concepts

- **What code coverage means:** A quantitative measurement of how much of the application's source/bytecode (instructions, branches, lines, methods, classes) was executed while running the automated test suite.
- **What code coverage proves:** It proves which paths, methods, and branches were *executed* at least once during tests, helping highlight completely untested logic or dead code.
- **What code coverage does not prove:** It does *not* prove the tests have meaningful assertions, that requirements are complete, that there are no logic bugs, concurrency issues, security flaws, or missing edge cases not represented in code (for example, omitting a null check still yields 100% coverage).
- **How to identify untested code:** Open `target/site/jacoco/index.html`, click into packages and classes with `< 100%` metrics, and inspect the color-coded source view:
  - **Green:** Covered
  - **Yellow:** Partially covered branch (at least one true/false path missed)
  - **Red:** Uncovered line/branch

---

## 8. Code Quality Analysis

> **Tooling note:** Neither `sonar-scanner` (SonarQube) nor a standalone SonarLint CLI is installed in this environment, and no SonarQube server/Maven plugin is configured. Therefore, **an actual SonarQube scan was NOT performed**. The summary below is a manual static code-quality review of all Java source and configuration files.

### Category Review

- **Bugs:** None found. Input validation guards against `null` students, `null`/blank names, and out-of-range marks (`< 0` or `> 100`). Missing IDs consistently throw `StudentNotFoundException`.
- **Code smells:** Minor opportunities for DTO separation and immutable/non-mutating creation (listed below).
- **Security vulnerabilities:** Minor risk from binding the JPA `@Entity` directly on `@RequestBody` (see below). H2 console is explicitly disabled (`spring.h2.console.enabled=false`).
- **Duplicate code:** Minimal. The two `@ExceptionHandler` methods in `StudentController` share the same `Map.of("error", ex.getMessage())` structure, which is clear and acceptable at this scale.
- **Naming conventions:** Follows standard Java conventions (`PascalCase` classes, `camelCase` methods/variables, `UPPER_SNAKE_CASE` constants) and descriptive test names (`method_scenario_expectedResult`).
- **Exception handling:** Clean separation between `StudentNotFoundException` (`404 Not Found`) and `IllegalArgumentException` (`400 Bad Request`), returning structured JSON error objects.
- **Unused code:** None. All classes, methods, fields, constants, and imports are used.
- **Separation of concerns:** Clean layered design (`StudentController` → `StudentService` → `StudentRepository` → `Student`), using constructor injection throughout (no field `@Autowired`).

### Findings Classified by Severity

| Severity | Area | Finding | Recommendation |
|---|---|---|---|
| **Critical** | – | None found. | – |
| **Major** | – | None found. | – |
| **Minor** | Security / API Design | `StudentController` binds and returns the JPA entity `Student` directly in REST endpoints. | Introduce request/response DTOs so clients cannot supply internal fields like `id` or `grade`. |
| **Minor** | Bug Prevention / Code Smell | **Fixed:** `StudentService.addStudent(Student)` now calls `student.setId(null)` before `save()` so `POST` always inserts a new row. | Covered by `addStudent_withExistingId_clearsIdBeforeSaving` unit test. |
| **Info** | Code Quality | `Student` does not override `equals()`, `hashCode()`, or `toString()`. | Add them if students will be compared by value or stored in `Set`/`Map` collections. |
| **Info** | Validation | Validation is performed manually in `StudentService` instead of Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Min`, `@Max`). | Optional enhancement for larger APIs; manual validation keeps this assignment minimal and easy to unit-test. |
| **Info** | Configuration | `application.properties` uses H2 default `sa` with an empty password. | Acceptable for local in-memory learning/tests only; use environment-provided credentials for real deployments. |

---

## 9. Test Execution Summary

Executed inside `assignment-8/` with Maven 3.9.16 and OpenJDK 17.0.18:

| Test Class | Type | Tests Run | Failures | Errors | Skipped | Time |
|---|---|---:|---:|---:|---:|---:|
| `StudentServiceTest` | JUnit 5 + Parameterized + Mockito | 25 | 0 | 0 | 0 | 0.568 s |
| `StudentControllerTest` | `@WebMvcTest` + MockMvc | 10 | 0 | 0 | 0 | 18.85 s |
| `StudentIntegrationTest` | `@SpringBootTest` + H2 | 3 | 0 | 0 | 0 | 6.131 s |
| **Total** | | **38** | **0** | **0** | **0** | **25.549 s** |

- `mvn clean test -o`: **BUILD SUCCESS** (38/38 passed, JaCoCo report generated after clearing OneDrive `ReadOnly` attribute on `target/`).
- `mvn verify -o`: **BUILD SUCCESS** (38/38 passed, JaCoCo report generated, JAR repackaged to `target/assignment-8-1.0.0.jar`).
