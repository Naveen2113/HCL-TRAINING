# Implementation Summary — Assignment 10

## Package Breakdown (`com.example.assignment10`)

| Package | Classes | Purpose |
| --- | --- | --- |
| *(root)* | `Assignment10Application` | Spring Boot entry point |
| `srp` | `StudentRecord`, `StudentManager` *(bad example)*, `StudentValidator`, `StudentRepository`, `InMemoryStudentRepository`, `StudentEmailService`, `ConsoleStudentEmailService`, `StudentService` | SRP violation analysis and clean refactoring |
| `strategy` | `DiscountStrategy`, `NoDiscountStrategy`, `PercentageDiscountStrategy`, `FixedDiscountStrategy`, `DiscountService` | Interchangeable discount calculation algorithms |
| `dependencyinversion` | `NotificationSender`, `EmailNotificationSender`, `SmsNotificationSender`, `NotificationService` | Constructor injection & DIP with `@Qualifier` |
| `factory` | `Notification`, `EmailNotification`, `SmsNotification`, `NotificationFactory` | Centralized notification object creation |
| `adapter` | `PaymentResult`, `PaymentProcessor`, `ThirdPartyPaymentGateway`, `PaymentGatewayAdapter`, `CheckoutService` | Wrapping an incompatible external payment gateway |
| `repository` | `Student`, `StudentRepository`, `StudentService`, `StudentController` | Spring Data JPA + H2 persistence separation & REST API |
| `builder` | `Student`, `StudentBuilder` | Fluent immutable object creation with validation |

## Bean Disambiguation
Because both `srp` and `repository` define a `StudentRepository` and `StudentService` (matching the assignment specification), explicit Spring bean names (`srpStudentRepository`, `srpStudentService`, `jpaStudentRepository`, `jpaStudentService`) and `@Qualifier` annotations prevent any bean collision at startup.

## Test Suites (`src/test/java/com/example/assignment10`)
- `srp/StudentValidatorTest` — valid, blank name, invalid email, marks boundaries (`@ParameterizedTest`).
- `srp/StudentServiceTest` — Mockito `InOrder` interaction verification and `verifyNoInteractions` on validation failure, plus `InMemoryStudentRepository` check.
- `strategy/DiscountStrategyTest` — all three strategies, capping behavior, strategy swapping, invalid inputs.
- `dependencyinversion/NotificationServiceTest` — Mockito `verify()`, input validation, null guard, interchangeable concrete senders.
- `factory/NotificationFactoryTest` — case-insensitive valid types, invalid/unsupported types (`@ParameterizedTest`).
- `adapter/PaymentGatewayAdapterTest` — unit conversion to cents, currency normalization, success/failure parsing, `CheckoutService` decoupling.
- `repository/StudentRepositoryTest` — `@DataJpaTest` against H2 for CRUD and case-insensitive queries.
- `repository/StudentServiceTest` — Mockito tests for business validation and repository delegation.
- `builder/StudentBuilderTest` — required-only, full object, trimming, missing required fields, marks bounds.
- `Assignment10ApplicationTests` — `@SpringBootTest` context load check.
