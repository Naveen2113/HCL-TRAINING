# Assignment 10 — SOLID Principles and Design Patterns

A clean, beginner-friendly **Spring Boot 3.5.10 (Java 17)** project demonstrating core **SOLID principles** and **five practical design patterns**, backed by JUnit 5 and Mockito tests.

## Assignment Objective

Practice identifying design problems in Java/Spring Boot applications and fixing them with well-known principles and patterns—without overengineering.

---

## Core Concepts (With Small Java Examples)

### What is SOLID?
SOLID is a set of five OOP design principles that keep code modular, readable, testable, and easy to change:
**S**ingle Responsibility, **O**pen/Closed, **L**iskov Substitution, **I**nterface Segregation, and **D**ependency Inversion.

### 1. Single Responsibility Principle (SRP)
A class should have **one reason to change**.
- **Bad example:** `StudentManager` validates input, stores students in a list, and sends emails all in one class.
- **Refactored:** `StudentValidator`, `StudentRepository`, `StudentEmailService`, and `StudentService` each handle one job.

```java
public StudentRecord registerStudent(StudentRecord student) {
    validator.validate(student);
    StudentRecord saved = repository.save(student);
    emailService.sendWelcomeEmail(saved);
    return saved;
}
```

### 2. Strategy Pattern
Lets you swap algorithms at runtime behind a common interface without changing the caller.

```java
double discount = discountService.calculateDiscount(1000.0, new PercentageDiscountStrategy(10.0));
double fixed = discountService.calculateDiscount(1000.0, new FixedDiscountStrategy(150.0));
```

### 3. Constructor Injection & Dependency Inversion (DIP)
High-level services depend on **interfaces**, and concrete implementations are passed into the constructor (instead of calling `new` inside the service).

```java
public NotificationService(
        @Qualifier("emailNotificationSender") NotificationSender notificationSender) {
    this.notificationSender = notificationSender;
}
```

### 4. Factory Pattern
Centralizes object creation so clients do not need to instantiate concrete classes directly.

```java
Notification notification = factory.createNotification("EMAIL");
String result = notification.send("arun@example.com", "Welcome!");
```

### 5. Adapter Pattern
Wraps an incompatible external interface so your application code does not have to change.

```java
PaymentProcessor processor = new PaymentGatewayAdapter(new ThirdPartyPaymentGateway());
PaymentResult result = processor.processPayment("STU-101", 49.99, "USD");
```

### 6. Repository Pattern
Separates database queries (Spring Data JPA + H2) from controllers and business logic.

```java
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    List<Student> findByDepartmentIgnoreCase(String department);
}
```

### 7. Builder Pattern
Builds complex objects step by step with readable code and validation, avoiding long constructors.

```java
Student student = StudentBuilder.builder()
    .name("Arun")
    .email("arun@example.com")
    .department("Computer Science")
    .marks(85)
    .build();
```

---

## Project Structure

```text
Assignment-10/
├── src/
│   ├── main/
│   │   ├── java/com/example/assignment10/
│   │   │   ├── srp/
│   │   │   ├── strategy/
│   │   │   ├── dependencyinversion/
│   │   │   ├── factory/
│   │   │   ├── adapter/
│   │   │   ├── repository/
│   │   │   ├── builder/
│   │   │   └── Assignment10Application.java
│   │   └── resources/application.properties
│   └── test/java/com/example/assignment10/
├── docs/
│   ├── Class-Diagrams.md
│   ├── Design-Rationale.md
│   ├── SOLID-Explanation.md
│   └── Design-Patterns-Explanation.md
├── submission/
│   ├── Assignment-10-Submission.md
│   └── Implementation-Summary.md
├── pom.xml
├── .gitignore
└── README.md
```

---

## How to Run the Project

```bash
cd Assignment-10
mvn spring-boot:run
```

REST endpoints available (backed by H2 in-memory DB):
- `POST /api/students` — create a student
- `GET /api/students` — list all students (optional `?department=...` filter)
- `GET /api/students/{id}` — fetch a student by ID
- `DELETE /api/students/{id}` — delete a student by ID

## How to Execute Tests

```bash
cd Assignment-10
mvn test
```

## Documentation Links
- [Class Diagrams](docs/Class-Diagrams.md)
- [Design Rationale (Why avoid unnecessary patterns)](docs/Design-Rationale.md)
- [SOLID Principles Explanation](docs/SOLID-Explanation.md)
- [Design Patterns Explanation](docs/Design-Patterns-Explanation.md)
- [Submission Checklist](submission/Assignment-10-Submission.md)
- [Implementation Summary](submission/Implementation-Summary.md)
