# Class Diagrams — Assignment 10

This document contains Mermaid class diagrams for every SOLID refactoring and design pattern implemented in `Assignment-10`. Every class, interface, field, and method name matches the actual source code in `src/main/java/com/example/assignment10`.

---

## 1. Single Responsibility Principle (SRP) — Refactored Design

```mermaid
classDiagram
    class StudentRecord {
        <<record>>
        +String name
        +String email
        +int marks
    }

    class StudentValidator {
        +validate(StudentRecord student) void
    }

    class StudentRepository {
        <<interface>>
        +save(StudentRecord student) StudentRecord
        +findByEmail(String email) Optional~StudentRecord~
        +findAll() List~StudentRecord~
    }

    class InMemoryStudentRepository {
        -Map~String, StudentRecord~ storage
        +save(StudentRecord student) StudentRecord
        +findByEmail(String email) Optional~StudentRecord~
        +findAll() List~StudentRecord~
    }

    class StudentEmailService {
        <<interface>>
        +sendWelcomeEmail(StudentRecord student) void
    }

    class ConsoleStudentEmailService {
        +sendWelcomeEmail(StudentRecord student) void
    }

    class StudentService {
        -StudentValidator validator
        -StudentRepository repository
        -StudentEmailService emailService
        +registerStudent(StudentRecord student) StudentRecord
        +getAllStudents() List~StudentRecord~
    }

    StudentService --> StudentValidator : validates with
    StudentService --> StudentRepository : saves using
    StudentService --> StudentEmailService : notifies using
    InMemoryStudentRepository ..|> StudentRepository : implements
    ConsoleStudentEmailService ..|> StudentEmailService : implements
    StudentService ..> StudentRecord : uses
    StudentValidator ..> StudentRecord : validates
    StudentRepository ..> StudentRecord : stores
    StudentEmailService ..> StudentRecord : reads
```

**Relationship Explanation:**
- `StudentService` coordinates registration without performing validation, storage, or email delivery itself.
- It delegates validation to `StudentValidator`, persistence to the `StudentRepository` interface, and notifications to the `StudentEmailService` interface.
- `InMemoryStudentRepository` and `ConsoleStudentEmailService` implement those interfaces, so they can be replaced independently.
- (For education, `StudentManager` also exists in the package to show the **bad** monolithic design, but it is not connected to the application workflow.)

---

## 2. Strategy Design Pattern

```mermaid
classDiagram
    class DiscountStrategy {
        <<interface>>
        +calculateDiscount(double amount) double
        +getStrategyName() String
    }

    class NoDiscountStrategy {
        +calculateDiscount(double amount) double
        +getStrategyName() String
    }

    class PercentageDiscountStrategy {
        -double percentage
        +calculateDiscount(double amount) double
        +getPercentage() double
        +getStrategyName() String
    }

    class FixedDiscountStrategy {
        -double fixedAmount
        +calculateDiscount(double amount) double
        +getFixedAmount() double
        +getStrategyName() String
    }

    class DiscountService {
        -DiscountStrategy defaultStrategy
        +calculateDiscount(double amount) double
        +calculateDiscount(double amount, DiscountStrategy strategy) double
        +calculateFinalAmount(double amount) double
        +calculateFinalAmount(double amount, DiscountStrategy strategy) double
    }

    NoDiscountStrategy ..|> DiscountStrategy : implements
    PercentageDiscountStrategy ..|> DiscountStrategy : implements
    FixedDiscountStrategy ..|> DiscountStrategy : implements
    DiscountService --> DiscountStrategy : delegates to
```

**Relationship Explanation:**
- `DiscountStrategy` defines a common contract (`calculateDiscount`) for all discount algorithms.
- `NoDiscountStrategy`, `PercentageDiscountStrategy`, and `FixedDiscountStrategy` provide interchangeable calculations.
- `DiscountService` holds a default strategy and also accepts any `DiscountStrategy` at runtime, so new discount rules do not require editing `DiscountService`.

---

## 3. Constructor Injection and Dependency Inversion Principle (DIP)

```mermaid
classDiagram
    class NotificationSender {
        <<interface>>
        +send(String recipient, String message) String
        +getChannel() String
    }

    class EmailNotificationSender {
        +send(String recipient, String message) String
        +getChannel() String
    }

    class SmsNotificationSender {
        +send(String recipient, String message) String
        +getChannel() String
    }

    class NotificationService {
        -NotificationSender notificationSender
        +NotificationService(NotificationSender notificationSender)
        +notifyUser(String recipient, String message) String
        +getActiveChannel() String
    }

    EmailNotificationSender ..|> NotificationSender : implements
    SmsNotificationSender ..|> NotificationSender : implements
    NotificationService --> NotificationSender : depends on abstraction
```

**Relationship Explanation:**
- `NotificationService` (high-level module) depends only on the `NotificationSender` interface, not on `EmailNotificationSender` or `SmsNotificationSender`.
- The concrete sender is passed in through the constructor (with `@Qualifier("emailNotificationSender")` in Spring), allowing easy swapping in production and mocking in unit tests.

---

## 4. Factory Design Pattern

```mermaid
classDiagram
    class Notification {
        <<interface>>
        +send(String recipient, String message) String
        +getType() String
    }

    class EmailNotification {
        +send(String recipient, String message) String
        +getType() String
    }

    class SmsNotification {
        +send(String recipient, String message) String
        +getType() String
    }

    class NotificationFactory {
        +createNotification(String type) Notification
    }

    EmailNotification ..|> Notification : implements
    SmsNotification ..|> Notification : implements
    NotificationFactory ..> Notification : returns
    NotificationFactory ..> EmailNotification : creates
    NotificationFactory ..> SmsNotification : creates
```

**Relationship Explanation:**
- Clients ask `NotificationFactory.createNotification(type)` for a `Notification` instead of calling `new EmailNotification()` or `new SmsNotification()` directly.
- Both concrete classes implement `Notification`, hiding object creation logic inside one place.

---

## 5. Adapter Design Pattern

```mermaid
classDiagram
    class PaymentResult {
        <<record>>
        +boolean success
        +String transactionId
        +String message
    }

    class PaymentProcessor {
        <<interface>>
        +processPayment(String customerId, double amount, String currency) PaymentResult
    }

    class ThirdPartyPaymentGateway {
        +executeCharge(int amountInCents, String isoCurrencyCode, String payerReference) String
    }

    class PaymentGatewayAdapter {
        -ThirdPartyPaymentGateway gateway
        +PaymentGatewayAdapter(ThirdPartyPaymentGateway gateway)
        +processPayment(String customerId, double amount, String currency) PaymentResult
    }

    class CheckoutService {
        -PaymentProcessor paymentProcessor
        +CheckoutService(PaymentProcessor paymentProcessor)
        +checkout(String customerId, double amount, String currency) PaymentResult
    }

    PaymentGatewayAdapter ..|> PaymentProcessor : implements
    PaymentGatewayAdapter --> ThirdPartyPaymentGateway : adapts calls to
    CheckoutService --> PaymentProcessor : uses target interface
    PaymentProcessor ..> PaymentResult : returns
    CheckoutService ..> PaymentResult : returns
```

**Relationship Explanation:**
- `CheckoutService` expects the `PaymentProcessor` interface (`processPayment` with decimal amount and `PaymentResult`).
- `ThirdPartyPaymentGateway` has an incompatible API (`executeCharge` taking integer cents and returning a colon-delimited string).
- `PaymentGatewayAdapter` implements `PaymentProcessor`, wraps `ThirdPartyPaymentGateway`, translates inputs/outputs, and shields `CheckoutService` from external API changes.

---

## 6. Repository Design Pattern

```mermaid
classDiagram
    class Student {
        <<Entity>>
        -Long id
        -String name
        -String email
        -String department
        -int marks
        -String phoneNumber
    }

    class JpaRepository~Student, Long~ {
        <<interface>>
        +save(Student) Student
        +findById(Long) Optional~Student~
        +findAll() List~Student~
        +deleteById(Long) void
    }

    class StudentRepository {
        <<interface>>
        +findByEmailIgnoreCase(String email) Optional~Student~
        +findByDepartmentIgnoreCase(String department) List~Student~
    }

    class StudentService {
        -StudentRepository studentRepository
        +createStudent(Student student) Student
        +getStudentById(Long id) Optional~Student~
        +getStudentByEmail(String email) Optional~Student~
        +getAllStudents() List~Student~
        +getStudentsByDepartment(String department) List~Student~
        +deleteStudent(Long id) void
    }

    class StudentController {
        -StudentService studentService
        +createStudent(Student student) ResponseEntity~Student~
        +getStudents(String department) List~Student~
        +getStudentById(Long id) ResponseEntity~Student~
        +deleteStudent(Long id) ResponseEntity~Void~
    }

    StudentRepository --|> JpaRepository~Student, Long~ : extends
    StudentController --> StudentService : calls business logic
    StudentService --> StudentRepository : accesses data through
    StudentRepository ..> Student : manages
```

**Relationship Explanation:**
- `StudentController` handles HTTP requests and delegates to `StudentService`.
- `StudentService` enforces validation rules and delegates all persistence work to `StudentRepository`.
- `StudentRepository` extends Spring Data's `JpaRepository`, separating SQL/ORM details from business logic.

---

## 7. Builder Design Pattern

```mermaid
classDiagram
    class Student {
        -Long id
        -String name
        -String email
        -String department
        -int marks
        -String phoneNumber
        ~Student(StudentBuilder builder)
        +getId() Long
        +getName() String
        +getEmail() String
        +getDepartment() String
        +getMarks() int
        +getPhoneNumber() String
    }

    class StudentBuilder {
        -Long id
        -String name
        -String email
        -String department
        -int marks
        -String phoneNumber
        -StudentBuilder()
        +builder()$ StudentBuilder
        +id(Long id) StudentBuilder
        +name(String name) StudentBuilder
        +email(String email) StudentBuilder
        +department(String department) StudentBuilder
        +marks(int marks) StudentBuilder
        +phoneNumber(String phoneNumber) StudentBuilder
        +build() Student
    }

    StudentBuilder ..> Student : validates & builds
```

**Relationship Explanation:**
- `StudentBuilder` exposes a fluent API (`name(...)`, `email(...)`, `department(...)`, `marks(...)`, etc.) starting from `StudentBuilder.builder()`.
- When `build()` is called, required fields and marks range are validated before constructing an immutable `Student` object.
