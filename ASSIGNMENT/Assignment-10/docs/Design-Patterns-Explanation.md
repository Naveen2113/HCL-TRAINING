# Design Patterns Explanation

This guide explains the five design patterns implemented in `Assignment-10`, the problem each solves, and where to inspect the code.

---

## 1. Strategy Pattern (`com.example.assignment10.strategy`)

- **Category:** Behavioral
- **Problem:** Computing student fee discounts with growing `if/else` blocks inside a single service makes it hard to add or change rules safely.
- **Solution:** Encapsulate each discount algorithm in its own class implementing `DiscountStrategy`.
- **Classes:** `DiscountStrategy`, `NoDiscountStrategy`, `PercentageDiscountStrategy`, `FixedDiscountStrategy`, `DiscountService`.
- **Benefit:** `DiscountService` works with any strategy without changing its internal code.

---

## 2. Factory Pattern (`com.example.assignment10.factory`)

- **Category:** Creational
- **Problem:** Scattering `new EmailNotification()` and `new SmsNotification()` checks throughout client code duplicates object-creation logic.
- **Solution:** Centralize creation inside `NotificationFactory.createNotification(String type)`, returning the common `Notification` interface.
- **Classes:** `Notification`, `EmailNotification`, `SmsNotification`, `NotificationFactory`.
- **Benefit:** Clients depend on `Notification` rather than concrete classes, and invalid types fail consistently in one place.

---

## 3. Adapter Pattern (`com.example.assignment10.adapter`)

- **Category:** Structural
- **Problem:** Our `CheckoutService` expects `PaymentProcessor.processPayment(customerId, amount, currency)`, while the external `ThirdPartyPaymentGateway` exposes `executeCharge(amountInCents, isoCurrencyCode, payerReference)` and returns a colon-delimited string.
- **Solution:** Create `PaymentGatewayAdapter`, which implements `PaymentProcessor` and translates parameters and results between the two APIs.
- **Classes:** `PaymentResult`, `PaymentProcessor`, `ThirdPartyPaymentGateway`, `PaymentGatewayAdapter`, `CheckoutService`.
- **Benefit:** External payment integrations can be replaced or updated without modifying `CheckoutService`.

---

## 4. Repository Pattern (`com.example.assignment10.repository`)

- **Category:** Architectural / Data Access
- **Problem:** Placing SQL/JPA queries inside controllers or business services mixes data access with business rules and makes testing slow and brittle.
- **Solution:** Expose database operations through `StudentRepository` (extending Spring Data's `JpaRepository<Student, Long>`).
- **Classes:** `Student`, `StudentRepository`, `StudentService`, `StudentController`.
- **Benefit:** Clean separation between HTTP layer (`StudentController`), business rules (`StudentService`), and H2 persistence (`StudentRepository`).

---

## 5. Builder Pattern (`com.example.assignment10.builder`)

- **Category:** Creational
- **Problem:** Constructing a `Student` with 6 fields (`id`, `name`, `email`, `department`, `marks`, `phoneNumber`) using a long positional constructor is error-prone and hard to read — especially when some fields are optional.
- **Solution:** Use `StudentBuilder` with fluent setter methods and validation inside `build()` to produce an immutable `Student` object.
- **Classes:** `Student`, `StudentBuilder`.
- **Benefit:** Readable, self-documenting object creation with required-field and range validation before the object is ever exposed.
