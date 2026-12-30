# Day 40 — JUnit 5 Test Execution Report (`JUNIT-TEST-REPORT.md`)

## 1. Execution Summary

- **Build Tool:** Apache Maven 3.9.16 (`mvn -f "day-36-to-day-40/pom.xml" test`)
- **Java Version:** OpenJDK 17.0.18
- **Spring Boot Version:** 3.5.9
- **Result:** `BUILD SUCCESS`
- **Total Tests Run:** **80**
- **Failures:** **0**
- **Errors:** **0**
- **Skipped:** **0**
- **Total Execution Time:** `02:34 min` (finished `2026-12-30T09:14:39+05:30`)

## 2. Suite-by-Suite Results

| Test Class | Location | Tests Run | Failures | Errors | Skipped | Time |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| `BooksApiMockMvcTest` | `src/test/java/com/example/booksapi/controller/` | 8 | 0 | 0 | 0 | 37.37 s |
| `BooksApiIntegrationTest` | `src/test/java/com/example/booksapi/integration/` | 6 | 0 | 0 | 0 | 52.86 s |
| `SecurityAndJwtIntegrationTest` | `day-40-junit-5/` | 7 | 0 | 0 | 0 | 10.36 s |
| `JwtServiceUnitTest` | `day-40-junit-5/` | 5 | 0 | 0 | 0 | 0.048 s |
| `AuthServiceUnitTest` | `day-40-junit-5/` | 6 | 0 | 0 | 0 | 0.909 s |
| `BookServiceUnitTest` | `src/test/java/com/example/booksapi/service/` | 7 | 0 | 0 | 0 | 0.755 s |
| `BorrowServiceUnitTest` | `day-40-junit-5/` | 3 | 0 | 0 | 0 | 0.128 s |
| `CategoryServiceUnitTest` | `src/test/java/com/example/booksapi/service/` | 5 | 0 | 0 | 0 | 0.140 s |
| `FeeCalculatorTest` | `day-40-junit-5/` | 25 | 0 | 0 | 0 | 0.179 s |
| `FeeStrategyTest` | `day-40-junit-5/` | 8 | 0 | 0 | 0 | 0.019 s |
| **Total** | | **80** | **0** | **0** | **0** | |

## 3. Day 40 Requirements Checklist

| Requirement | Where Verified |
| --- | --- |
| `FeeCalculator` with named constants (no magic numbers) | `day-40-junit-5/FeeCalculator.java` (`GRACE_PERIOD_DAYS`, `MAX_OVERDUE_DAYS`, `MIN_FEE`, `MAX_LATE_FEE_CAP`, `LOST_BOOK_PROCESSING_FEE`, `MAX_REPLACEMENT_COST`) |
| Strategy pattern implementations | `LateFeeStrategy`, `StandardFeeStrategy` (10.00/day), `PremiumFeeStrategy` (5.00/day), `StudentFeeStrategy` (2.00/day) |
| Arrange-Act-Assert structure | `FeeCalculatorTest`, `AuthServiceUnitTest`, `JwtServiceUnitTest`, `BorrowServiceUnitTest` |
| Lifecycle annotations | `@BeforeAll`, `@AfterAll`, `@BeforeEach`, `@AfterEach` in `FeeCalculatorTest` |
| Assertions used | `assertEquals()`, `assertThrows()`, `assertAll()`, `assertTrue()`, `assertFalse()` |
| Readable descriptions | `@DisplayName` across all Day 40 test classes |
| Parameterized tests | `@ParameterizedTest` with `@CsvSource` (11 rows) & `@MethodSource` (4 + 6 rows) |
| Boundary & exception coverage (≥ 8 cases) | 25 tests in `FeeCalculatorTest` covering normal, zero, grace boundary (2→3 days), cap boundary (52 vs 120 days), max overdue days (3650 vs 3651), negative days, null tier, lost book surcharge, invalid replacement cost |
| Mockito service unit tests | `AuthServiceUnitTest`, `BorrowServiceUnitTest`, `BookServiceUnitTest`, `CategoryServiceUnitTest` |
