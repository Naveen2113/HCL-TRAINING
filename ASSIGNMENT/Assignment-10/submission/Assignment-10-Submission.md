# Assignment 10 — Submission Document

## Topic
SOLID Principles and Design Patterns in Java / Spring Boot

## Project Location
`HCL-TRAINING/ASSIGNMENT/Assignment-10`

## Technology Stack
- Java 17
- Spring Boot 3.5.10
- Maven
- Spring Web
- Spring Data JPA
- H2 In-Memory Database
- JUnit 5 & Mockito

## Requirement Checklist

| # | Requirement | Status | Location |
| --- | --- | --- | --- |
| 1 | SRP violation identified and refactored | Done | `srp/StudentManager.java` (bad), `StudentValidator.java`, `StudentRepository.java`, `StudentEmailService.java`, `StudentService.java` |
| 2 | Strategy interface with at least two interchangeable algorithms | Done | `strategy/` (`NoDiscountStrategy`, `PercentageDiscountStrategy`, `FixedDiscountStrategy`, `DiscountService`) |
| 3 | Constructor injection using abstraction (DIP) | Done | `dependencyinversion/` (`NotificationSender`, `EmailNotificationSender`, `SmsNotificationSender`, `NotificationService`) |
| 4 | Factory pattern use case and implementation | Done | `factory/` (`Notification`, `EmailNotification`, `SmsNotification`, `NotificationFactory`) |
| 5 | Adapter pattern use case and implementation | Done | `adapter/` (`PaymentProcessor`, `ThirdPartyPaymentGateway`, `PaymentGatewayAdapter`, `CheckoutService`) |
| 6 | Repository pattern use case and implementation | Done | `repository/` (`Student`, `StudentRepository`, `StudentService`, `StudentController`) |
| 7 | Builder pattern use case and implementation | Done | `builder/` (`Student`, `StudentBuilder`) |
| 8 | Explanation of unnecessary design patterns | Done | `docs/Design-Rationale.md` |
| 9 | Class diagrams using Mermaid | Done | `docs/Class-Diagrams.md` |
| 10 | Source code and design rationale | Done | `src/`, `docs/`, `README.md` |
| 11 | JUnit 5 and Mockito tests | Done | `src/test/java/com/example/assignment10/` |
| 12 | Successful Maven build (`mvn test`) | Verified | See final build output / summary |

## Notes
- Previous assignments (`Assignment-1` to `Assignment-9`) were not modified.
- `StudentManager` is kept strictly as an educational anti-pattern and is not registered as a Spring bean or used in the workflow.
