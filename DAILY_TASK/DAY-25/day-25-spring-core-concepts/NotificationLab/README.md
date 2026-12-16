# NotificationLab – Day 25 Practical Project

**NotificationLab** is a beginner-friendly Spring Boot application created for **DAY-25: Spring Core Concepts**. It demonstrates Spring IoC, Dependency Injection (using **Constructor Injection only**), bean stereotypes, configuration, lifecycle callbacks, bean scopes, and conflict resolution (`@Primary` and `@Qualifier`).

---

## Project Structure

```text
NotificationLab/
├── src/
│   ├── main/
│   │   ├── java/com/example/notificationlab/
│   │   │   ├── NotificationLabApplication.java
│   │   │   ├── config/
│   │   │   │   ├── CustomNotificationTemplate.java
│   │   │   │   └── NotificationConfig.java
│   │   │   ├── lifecycle/
│   │   │   │   └── NotificationLifecycleBean.java
│   │   │   ├── notification/
│   │   │   │   ├── NotificationSender.java
│   │   │   │   ├── EmailNotificationSender.java
│   │   │   │   └── SMSNotificationSender.java
│   │   │   ├── scope/
│   │   │   │   ├── SingletonBean.java
│   │   │   │   └── PrototypeBean.java
│   │   │   └── service/
│   │   │       └── NotificationService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/notificationlab/
│           └── NotificationLabApplicationTests.java
├── pom.xml
└── README.md
```

---

## Concepts Demonstrated

| Concept | Class / Annotation | What Is Demonstrated |
|---|---|---|
| **IoC & ApplicationContext** | `NotificationLabApplication` | Spring creates and manages all beans inside `ApplicationContext`. |
| **Constructor Injection** | `NotificationService`, `NotificationLabApplication` | All dependencies are passed via constructors (`private final` fields). |
| **@Component** | `EmailNotificationSender`, `SMSNotificationSender` | Registers notification implementations as Spring beans with explicit bean names. |
| **@Service** | `NotificationService` | Marks the business service layer bean. |
| **@Primary** | `SMSNotificationSender` | Selected by default when retrieving `NotificationSender.class` from `ApplicationContext`. |
| **@Qualifier** | `NotificationService` (`@Qualifier("emailNotificationSender")`) | Overrides `@Primary` and injects `EmailNotificationSender`. |
| **@Configuration & @Bean** | `NotificationConfig`, `CustomNotificationTemplate` | Registers a plain Java class manually as a Spring bean without `@Component`. |
| **Bean Lifecycle** | `NotificationLifecycleBean` | Executes `@PostConstruct` on startup and `@PreDestroy` when `context.close()` runs. |
| **Singleton Scope** | `SingletonBean` (`@Scope("singleton")`) | Two `getBean()` calls return the exact same object reference (`s1 == s2` is `true`). |
| **Prototype Scope** | `PrototypeBean` (`@Scope("prototype")`) | Two `getBean()` calls create two distinct object references (`p1 == p2` is `false`). |

---

## How to Build, Test, and Run

From inside `day-25-spring-core-concepts/NotificationLab`:

```bash
# Run unit and integration tests
mvn test

# Package the application
mvn clean package

# Run the application
mvn spring-boot:run
```
