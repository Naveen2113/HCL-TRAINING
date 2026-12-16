# DAY-25 – Spring Core Concepts Reference Guide

This guide explains the 20 foundational Spring Core concepts covered in Day-25 in simple, beginner-friendly language alongside concise Java examples and interview-ready definitions.

---

## 1. Inversion of Control (IoC)

**Simple Explanation:**  
In regular Java programs, your code creates objects manually using `new` and controls when they are created and wired together. With **Inversion of Control (IoC)**, you hand over that responsibility to the Spring Framework. Instead of your code calling the framework to create dependencies, the framework creates, configures, and injects objects into your classes.

**Interview Definition:**  
> *Inversion of Control is a design principle in which the control of object creation, lifecycle management, and dependency wiring is transferred from application code to an external container or framework.*

---

## 2. Dependency Injection (DI)

**Simple Explanation:**  
**Dependency Injection** is the specific pattern Spring uses to achieve IoC. When Class A needs Class B to do its work (for example, `NotificationService` needs `NotificationSender`), Class A does not instantiate Class B itself. Instead, Spring supplies ("injects") Class B into Class A from the outside.

```java
// Without DI (tightly coupled)
public class NotificationService {
    private final NotificationSender sender = new EmailNotificationSender();
}

// With DI (loosely coupled via constructor injection)
@Service
public class NotificationService {
    private final NotificationSender sender;

    public NotificationService(NotificationSender sender) {
        this.sender = sender;
    }
}
```

**Interview Definition:**  
> *Dependency Injection is a design pattern implementing IoC where an object's dependencies are provided by an external assembler (the Spring container) rather than constructed internally by the object itself.*

---

## 3. Spring IoC Container

**Simple Explanation:**  
The **Spring IoC Container** is the engine inside Spring that reads your annotations and configuration classes, creates objects (beans), wires their dependencies together, manages their scope, and runs their lifecycle callbacks (`@PostConstruct` / `@PreDestroy`).

**Interview Definition:**  
> *The Spring IoC Container is the core mechanism of the Spring Framework responsible for instantiating, configuring, assembling, and managing the complete lifecycle of Spring beans.*

---

## 4. `ApplicationContext`

**Simple Explanation:**  
`ApplicationContext` is the main interface representing the Spring IoC Container in modern Spring and Spring Boot applications. It holds all registered beans and provides methods like `getBean(...)`, `containsBean(...)`, and `getBeanNamesForType(...)`, as well as internationalization, event publishing, and environment/property support.

```java
ConfigurableApplicationContext context =
        SpringApplication.run(NotificationLabApplication.class, args);
NotificationSender sender = context.getBean(NotificationSender.class);
context.close(); // triggers @PreDestroy callbacks
```

**Interview Definition:**  
> *`ApplicationContext` is Spring's central, full-featured IoC container interface (extending `BeanFactory`) that manages bean definitions, dependency injection, application events, and resource loading.*

---

## 5. Spring Beans

**Simple Explanation:**  
A **Spring Bean** is simply any Java object that is created, managed, and wired by the Spring IoC Container. If you create an object yourself with `new MyClass()`, it is just a regular Java object—not a Spring bean—unless Spring manages it (via `@Component`, `@Service`, `@Repository`, or `@Bean`).

**Interview Definition:**  
> *A Spring Bean is an object instantiated, assembled, and lifecycle-managed by the Spring IoC container based on configuration metadata (annotations or Java `@Configuration`).*

---

## 6. Constructor Injection

**Simple Explanation:**  
With **Constructor Injection**, a class declares its required dependencies as `private final` fields and accepts them as parameters in its constructor. Spring automatically passes the matching beans when creating the class. (If there is only one constructor, `@Autowired` is optional in modern Spring.)

```java
@Service
public class NotificationService {

    private final NotificationSender notificationSender;

    public NotificationService(@Qualifier("emailNotificationSender") NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }
}
```

**Interview Definition:**  
> *Constructor Injection is a dependency injection technique in which the IoC container provides a bean's required dependencies through its class constructor at instantiation time.*

---

## 7. Setter Injection vs Field Injection vs Constructor Injection

| Aspect | Constructor Injection | Setter Injection | Field Injection |
|---|---|---|---|
| **How it works** | Dependencies passed via constructor parameters | Dependencies passed via `setXxx(...)` with `@Autowired` | `@Autowired` placed directly on fields |
| **Immutability (`final`)** | Supported (`private final`) | Not supported | Not supported |
| **Required vs Optional** | Best for mandatory dependencies | Best for optional/reconfigurable dependencies | Hides whether dependencies are required |
| **Null safety** | Guarantees non-null dependencies at creation | Risk of `NullPointerException` if setter is not called | Risk of `NullPointerException` outside Spring |
| **Unit Testing** | Very easy (`new MyService(mockRepo)`) | Easy, though requires calling setters manually | Hard—requires reflection or Spring context |
| **Circular Dependency Detection** | Fails fast at startup | May mask or defer issues | Hides design flaws |

```java
// 1. Constructor Injection (Recommended)
public class CourseService {
    private final CourseRepository repo;
    public CourseService(CourseRepository repo) { this.repo = repo; }
}

// 2. Setter Injection (Theoretical comparison)
public class CourseService {
    private CourseRepository repo;
    @Autowired
    public void setRepo(CourseRepository repo) { this.repo = repo; }
}

// 3. Field Injection (Theoretical comparison - discouraged)
public class CourseService {
    @Autowired
    private CourseRepository repo;
}
```

**Interview Definition:**  
> *Constructor injection wires mandatory dependencies at instantiation and enforces immutability; setter injection allows optional or mutable dependencies after construction; field injection injects directly via reflection, bypassing constructors and setters at the cost of testability and immutability.*

---

## 8. Why Constructor Injection Is Recommended

1. **Immutability:** Fields can be marked `final`, ensuring dependencies cannot change unexpectedly after object creation.
2. **Guaranteed Valid State:** The object cannot even be constructed without its required dependencies, preventing `NullPointerException` bugs.
3. **Plain Java Unit Testing:** You can instantiate the class directly in JUnit tests (`new NotificationService(mockSender)`) without booting Spring or using reflection.
4. **Clear Design Smell Detection:** If a constructor grows to 7–8 parameters, it immediately signals that the class has too many responsibilities and should be refactored.
5. **Framework Independence:** Your class does not need Spring-specific annotations on fields (single-constructor classes don't even require `@Autowired`).

**Interview Definition:**  
> *Constructor injection is recommended by the Spring team because it enables `final` immutable fields, guarantees fully initialized objects, simplifies pure unit testing without reflection, and surfaces circular or excessive dependencies early.*

---

## 9. `@Component`

**Simple Explanation:**  
`@Component` is the general-purpose stereotype annotation placed on a Java class so Spring's component scan detects it automatically and registers it as a bean in the IoC container.

```java
@Component("emailNotificationSender")
public class EmailNotificationSender implements NotificationSender {
    @Override
    public void sendNotification(String message) {
        System.out.println("[EMAIL] " + message);
    }
}
```

**Interview Definition:**  
> *`@Component` is a class-level stereotype annotation that marks a Java class as a Spring-managed component eligible for automatic detection during component scanning.*

---

## 10. `@Service`

**Simple Explanation:**  
`@Service` is a specialized form of `@Component` used on **business/service-layer** classes. Technically it registers a bean just like `@Component`, while clearly communicating to developers that the class holds business logic.

```java
@Service
public class NotificationService {
    // Business logic coordinating notification delivery
}
```

**Interview Definition:**  
> *`@Service` is a specialization of `@Component` indicating that a class belongs to the service layer and encapsulates business logic.*

---

## 11. `@Repository`

**Simple Explanation:**  
`@Repository` is a specialized `@Component` used on **data access (DAO / repository)** classes that talk to databases. In addition to registering the bean, Spring automatically translates low-level database/SQL exceptions into Spring's unified `DataAccessException` hierarchy.

```java
@Repository
public class CourseRepository {
    // Database persistence operations for Course entities
}
```

**Interview Definition:**  
> *`@Repository` is a specialization of `@Component` for the persistence layer that enables automatic component scanning and Spring's platform-independent persistence exception translation.*

---

## 12. `@Configuration`

**Simple Explanation:**  
`@Configuration` marks a Java class as a source of bean definitions. Spring processes `@Configuration` classes using CGLIB proxies so that `@Bean` methods inside them return properly managed singleton beans (even if one `@Bean` method calls another).

```java
@Configuration
public class NotificationConfig {
    @Bean
    public CustomNotificationTemplate customNotificationTemplate() {
        return new CustomNotificationTemplate("[CUSTOM-TEMPLATE]");
    }
}
```

**Interview Definition:**  
> *`@Configuration` is a class-level annotation indicating that a class declares one or more `@Bean` methods to be processed by the Spring container to generate bean definitions at runtime.*

---

## 13. `@Bean` (and How It Differs from `@Component`)

**Simple Explanation:**  
`@Bean` is placed on a **method** inside a `@Configuration` class. Whatever object that method constructs and returns is registered as a Spring bean.

**`@Bean` vs `@Component`:**
- `@Component` goes on **your own class** and relies on automatic classpath scanning.
- `@Bean` goes on a **factory method** inside `@Configuration`, giving you full Java control over how the object is created—especially useful for **third-party classes** (e.g., `ObjectMapper`, `RestTemplate`, `PasswordEncoder`) or classes that require conditional/complex constructor arguments.

**Interview Definition:**  
> *`@Bean` is a method-level annotation used inside `@Configuration` classes to explicitly instantiate, configure, and register a bean whose creation logic cannot or should not be handled via `@Component` autoscanning.*

---

## 14. Singleton Scope

**Simple Explanation:**  
`singleton` is the **default** scope in Spring. Spring creates **only one instance** of the bean per `ApplicationContext` and shares that same instance everywhere it is injected or requested.

```java
@Component
@Scope("singleton")
public class SingletonBean { }
```

**Interview Definition:**  
> *Singleton scope ensures that the Spring IoC container creates exactly one shared instance of a bean definition per container lifecycle.*

---

## 15. Prototype Scope

**Simple Explanation:**  
With `prototype` scope, Spring creates a **brand-new object instance** every single time the bean is requested from `ApplicationContext` or injected into another bean. Also note: Spring manages creation (`@PostConstruct`) for prototype beans, **not** destruction (`@PreDestroy`).

```java
@Component
@Scope("prototype")
public class PrototypeBean { }
```

**Interview Definition:**  
> *Prototype scope instructs the Spring IoC container to instantiate a new, independent bean instance each time a request for that specific bean is made.*

---

## 16. `@PostConstruct`

**Simple Explanation:**  
`@PostConstruct` (from `jakarta.annotation.PostConstruct`) marks a method that Spring executes **once, automatically, right after** the bean is created and all dependencies have been injected. It is ideal for startup checks, warming caches, or validating configuration.

```java
@Component
public class NotificationLifecycleBean {
    @PostConstruct
    public void init() {
        System.out.println("Bean initialized and dependencies are ready.");
    }
}
```

**Interview Definition:**  
> *`@PostConstruct` is a lifecycle callback annotation designating a method to be invoked once immediately after dependency injection is complete and before the bean is put into service.*

---

## 17. `@PreDestroy`

**Simple Explanation:**  
`@PreDestroy` (from `jakarta.annotation.PreDestroy`) marks a cleanup method that Spring calls **just before** a singleton bean is removed when the `ApplicationContext` shuts down cleanly (for example, via `context.close()`). It is used to close connections, flush buffers, or release resources.

```java
@Component
public class NotificationLifecycleBean {
    @PreDestroy
    public void cleanup() {
        System.out.println("Bean is being destroyed. Releasing resources...");
    }
}
```

**Interview Definition:**  
> *`@PreDestroy` is a lifecycle callback annotation marking a method executed by the Spring container immediately prior to destroying a singleton bean during context shutdown.*

---

## 18. `@Qualifier`

**Simple Explanation:**  
When multiple beans implement the same interface (like `EmailNotificationSender` and `SMSNotificationSender` both implementing `NotificationSender`), Spring needs to know which one you want. `@Qualifier("beanName")` tells Spring **by exact bean name** which implementation to inject. Even if another bean has `@Primary`, `@Qualifier` wins!

```java
@Service
public class NotificationService {
    private final NotificationSender sender;

    public NotificationService(@Qualifier("emailNotificationSender") NotificationSender sender) {
        this.sender = sender;
    }
}
```

**Interview Definition:**  
> *`@Qualifier` is a disambiguation annotation used alongside dependency injection to specify the exact bean name when multiple candidate beans of the same type exist in the container.*

---

## 19. `@Primary`

**Simple Explanation:**  
`@Primary` designates a **default** bean when multiple beans implement the same interface and no `@Qualifier` is provided. Whenever someone asks for `NotificationSender` without specifying a qualifier (or calls `context.getBean(NotificationSender.class)`), Spring picks the `@Primary` bean.

```java
@Component("smsNotificationSender")
@Primary
public class SMSNotificationSender implements NotificationSender {
    @Override
    public void sendNotification(String message) {
        System.out.println("[SMS] " + message);
    }
}
```

**Interview Definition:**  
> *`@Primary` indicates that a bean should be given preference as the default candidate when multiple beans of the same type qualify for autowiring and no `@Qualifier` is specified.*

---

## 20. Annotation-Based Configuration vs Java-Based Configuration

| Aspect | Annotation-Based Configuration | Java-Based Configuration |
|---|---|---|
| **Primary Annotations** | `@Component`, `@Service`, `@Repository`, `@Controller` | `@Configuration`, `@Bean` |
| **Discovery** | Automatic via `@ComponentScan` / `@SpringBootApplication` | Explicit factory methods in configuration classes |
| **Best Used For** | Your own application classes (controllers, services, repositories) | Third-party classes, custom construction logic, conditional setup |
| **Control** | Spring instantiates classes directly via constructor | You write the `new ...()` code and configuration logic yourself |
| **Real-World Usage** | Used together in modern Spring Boot apps—annotations for business classes, `@Configuration`/`@Bean` for infrastructure beans |

**Interview Definition:**  
> *Annotation-based configuration uses stereotype annotations (`@Component`, `@Service`, `@Repository`) and component scanning to register application classes automatically, whereas Java-based configuration uses `@Configuration` classes and `@Bean` methods to define and wire beans programmatically—especially useful for external libraries and complex setup.*
