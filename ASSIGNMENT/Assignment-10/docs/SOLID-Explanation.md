# SOLID Principles Explanation

SOLID is an acronym for five object-oriented design principles that make software easier to understand, extend, test, and maintain.

| Letter | Principle | One-Line Meaning |
| --- | --- | --- |
| **S** | Single Responsibility Principle (SRP) | A class should have only one reason to change. |
| **O** | Open/Closed Principle (OCP) | Open for extension, closed for modification. |
| **L** | Liskov Substitution Principle (LSP) | Subtypes must be usable anywhere their parent type is expected. |
| **I** | Interface Segregation Principle (ISP) | Prefer small, focused interfaces over large, bloated ones. |
| **D** | Dependency Inversion Principle (DIP) | Depend on abstractions (interfaces), not concrete classes. |

---

## Single Responsibility Principle (SRP) in Assignment 10

### Before — Bad Design (`srp/StudentManager.java`)
`StudentManager` handles **three** unrelated jobs inside one method:
1. Validates student input (`name`, `email`, `marks`).
2. Stores the student in an internal list (database concern).
3. Composes and records a welcome email (notification concern).

If validation rules change, storage moves to a database, or email templates change, the **exact same class** must be edited — risking regressions across unrelated features.

### After — Refactored Design (`srp/`)
- `StudentValidator` — validates input rules only.
- `StudentRepository` / `InMemoryStudentRepository` — persists and retrieves records only.
- `StudentEmailService` / `ConsoleStudentEmailService` — sends notifications only.
- `StudentService` — coordinates the three collaborators via constructor injection.

Each class now has **one clear responsibility** and can be tested independently with Mockito.

---

## Dependency Inversion Principle (DIP) in Assignment 10

### Key Concept (`dependencyinversion/`)
Instead of `NotificationService` creating `new EmailNotificationSender()` internally:
- Both `NotificationService` and concrete senders (`EmailNotificationSender`, `SmsNotificationSender`) depend on the `NotificationSender` interface.
- Spring injects the chosen implementation through the constructor using `@Qualifier("emailNotificationSender")`.

### Benefits Demonstrated
- **Loose coupling:** `NotificationService` does not know how emails or SMS messages are delivered.
- **Testability:** Mockito can inject a mock `NotificationSender` without sending real messages.
- **Maintainability:** Changes inside `EmailNotificationSender` do not affect `NotificationService`.
- **Extensibility:** Adding `WhatsAppNotificationSender` requires only a new implementation of `NotificationSender`.

---

## Connection to the Other SOLID Principles

- **OCP:** Adding a new discount rule in `strategy/` means adding a new class implementing `DiscountStrategy` — `DiscountService` never changes.
- **LSP:** Any `DiscountStrategy` or `NotificationSender` implementation can substitute another without breaking callers.
- **ISP:** Interfaces like `NotificationSender`, `DiscountStrategy`, and `PaymentProcessor` are intentionally tiny (1–2 methods each).
