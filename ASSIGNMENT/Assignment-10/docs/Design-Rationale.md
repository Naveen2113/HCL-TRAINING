# Design Rationale — Using Design Patterns Wisely

## 1. What Are Design Patterns?

A design pattern is a **proven, reusable solution to a recurring software design problem**. Patterns are not copy-paste libraries; they are structured blueprints describing how classes and interfaces collaborate to solve issues like tight coupling, rigid object creation, incompatible interfaces, or complex constructors.

## 2. Why Are Design Patterns Useful?

When applied to a real problem, patterns provide:
- **Shared vocabulary:** Saying "this uses a Strategy" or "this is an Adapter" communicates intent instantly to teammates.
- **Maintainability:** Changes stay localized to a single class instead of rippling through the whole application.
- **Testability:** Abstractions allow mocking external gateways, databases, and notification providers cleanly in unit tests.
- **Extensibility:** New discount rules or notification channels can be added without modifying stable core services.

## 3. When Should You Use a Design Pattern?

Use a pattern only when you can clearly identify the **actual design pain** it resolves:

| Real Problem | Appropriate Pattern | How Assignment 10 Applies It |
| --- | --- | --- |
| Multiple interchangeable algorithms with `if/else` growth | **Strategy** | `DiscountService` switches between `NoDiscountStrategy`, `PercentageDiscountStrategy`, and `FixedDiscountStrategy` |
| Clients should not know concrete construction details | **Factory** | `NotificationFactory` creates `EmailNotification` or `SmsNotification` from a type string |
| An external API's method signature does not match yours | **Adapter** | `PaymentGatewayAdapter` adapts `ThirdPartyPaymentGateway` to `PaymentProcessor` |
| Business logic mixed with SQL/persistence details | **Repository** | `StudentRepository` isolates H2/JPA queries from `StudentService` |
| Too many constructor parameters or optional fields | **Builder** | `StudentBuilder` creates immutable `Student` objects with readable validation |

## 4. Why Unnecessary Patterns Introduce Complexity

Adding a pattern **without a real design need** (often called *patternitis* or speculative overengineering) creates real costs:
- **Extra files and indirection:** Jumping through 4 interfaces and 2 factories just to run 3 lines of logic makes code harder to read and debug.
- **Higher onboarding cost:** New developers spend more time tracing abstractions than understanding business behavior.
- **Rigid architecture:** Guessing wrong about future requirements produces the *wrong* abstraction, which is often harder to refactor than plain code.
- **Unnecessary maintenance:** Every extra interface, wrapper, and config class must be kept in sync when requirements change.

## 5. How Overengineering Affects Maintainability

Consider these practical counter-examples:
- **Factory for one class:** Creating `StudentReportFactory` + `StudentReport` interface when there is only ever one `PdfStudentReport` adds two useless files. A simple `new PdfStudentReport()` or Spring bean is clearer.
- **Builder for a 2-field class:** Adding a 60-line builder for a class like `Point(int x, int y)` hurts readability. A Java `record Point(int x, int y) {}` solves it in one line.
- **Strategy for a fixed formula:** Wrapping a single calculation that never changes in a Strategy interface adds indirection with zero benefit.
- **Adapter for code you own:** Writing an adapter between two internal classes you control is usually unnecessary — just update the method signature directly.

## 6. How to Choose the Simplest Appropriate Solution

Follow this pragmatic checklist before introducing any pattern:
1. **Start simple:** Write clear, direct code first (small methods, Java records, plain classes).
2. **Wait for real friction:** Look for concrete symptoms — duplicate logic, growing `switch`/`if-else` chains, hard-to-mock dependencies, unreadable constructors, or incompatible third-party APIs.
3. **Apply the smallest pattern that solves the pain:** Introduce only the abstraction you need today, not hypothetical layers for "someday."
4. **Verify with tests:** If a pattern truly improves the design, unit tests will become noticeably simpler and more focused.

> **Core takeaway:** Design patterns are tools to **solve actual problems**, not checkboxes to inflate class count. Clean, simple code that meets current requirements is always better than clever, overengineered code.
