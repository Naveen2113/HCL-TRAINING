# Day-26: Spring Boot Fundamentals (`course-service`)

## 1. Day-26 Objective

Understand and apply core Spring Boot fundamentals—auto-configuration, starters, layered project structure, externalized configuration (`application.yml` and `application.properties`), `@ConfigurationProperties`, Spring profiles (`dev` / `prod`), Actuator, DevTools, and conditional beans—by building a clean REST API service.

---

## 2. Project Overview

`course-service` is a simple course management REST service built with Spring Boot. It uses an in-memory repository of sample training courses (no database) and demonstrates how Spring Boot configures web endpoints, externalized settings, environment-specific profiles, and health/info monitoring out of the box.

---

## 3. Technologies Used

- **Java 17**
- **Spring Boot 3.5.10**
- **Maven**
- **Spring Web** (embedded Tomcat + Spring MVC + Jackson)
- **Spring Boot Actuator**
- **Spring Boot DevTools**
- **Spring Boot Configuration Processor**
- **JUnit 5 & Spring Boot Test (MockMvc)**

---

## 4. Project Structure

```text
course-service/
├── src/main/java/com/hcl/courseservice/
│   ├── CourseServiceApplication.java
│   ├── controller/
│   │   └── CourseController.java
│   ├── service/
│   │   └── CourseService.java
│   ├── repository/
│   │   └── CourseRepository.java
│   ├── model/
│   │   └── Course.java
│   └── config/
│       ├── CourseProperties.java
│       └── AppConfig.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   ├── application-prod.yml
│   └── application.properties
├── src/test/java/com/hcl/courseservice/
├── pom.xml
└── README.md
```

- **controller**: Handles HTTP requests and responses (`/api/courses`).
- **service**: Contains business logic and reads configuration via `CourseProperties`.
- **repository**: Stores and retrieves sample `Course` data in memory.
- **model**: Plain Java object (`Course`) representing a course.
- **config**: Holds `@ConfigurationProperties` and `@Configuration` classes.

---

## 5. Spring Boot Auto-Configuration

**Auto-configuration** means Spring Boot automatically creates and wires common beans at startup instead of requiring manual XML or Java bean definitions.

- **How it works**: `@SpringBootApplication` enables `@EnableAutoConfiguration`, which checks what libraries are on the classpath and what beans are already defined.
- **How dependencies influence it**: Adding `spring-boot-starter-web` puts `DispatcherServlet`, Tomcat, and Jackson on the classpath, so Spring Boot automatically starts an embedded web server and configures JSON serialization.
- **`@ConditionalOnClass`**: Tells Spring Boot to apply a configuration class or bean only when a specific class exists on the classpath (for example, configuring Tomcat only if Tomcat classes are present).
- **`@ConditionalOnMissingBean`**: Tells Spring Boot (or our own `@Configuration`) to create a default bean only if the developer has not already defined a custom bean of that type.

### Viewing the Auto-Configuration Report (`--debug`)

Run the application with `--debug` to print the **Conditions Evaluation Report** showing which auto-configurations matched (Positive matches) and which did not (Negative matches):

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--debug
```

Or when running the packaged JAR:

```bash
java -jar target/course-service-0.0.1-SNAPSHOT.jar --debug
```

---

## 6. Spring Boot Starters

Starters are curated dependency descriptors in `pom.xml`. Instead of hunting for compatible versions of Spring MVC, Jackson, Tomcat, and logging individually, adding a single starter brings in all tested and compatible libraries together.

| Starter in `pom.xml` | Purpose |
| --- | --- |
| `spring-boot-starter-web` | Builds REST APIs using Spring MVC, Jackson JSON support, and embedded Tomcat |
| `spring-boot-starter-actuator` | Adds production-ready monitoring endpoints such as `/actuator/health` and `/actuator/info` |
| `spring-boot-starter-devtools` | Enables automatic restart during local development when code or config changes |
| `spring-boot-starter-test` | Provides JUnit 5, Spring Test, AssertJ, and MockMvc for unit and integration testing |

---

## 7. ConfigurationProperties

`CourseProperties` binds settings under the `app.course` prefix in YAML into a strongly typed Java object:

```yaml
app:
  course:
    app-name: Course Service
    default-duration: 30
    max-courses: 100
```

- Enabled via `@ConfigurationProperties(prefix = "app.course")` on `CourseProperties` and `@EnableConfigurationProperties(CourseProperties.class)` on `CourseServiceApplication`.
- Injected into `CourseService`, `AppConfig`, and the startup `CommandLineRunner` using constructor/parameter injection—nothing is hardcoded inside the service.
- `spring-boot-configuration-processor` generates IDE metadata so properties like `app.course.app-name` get auto-completion.

---

## 8. `application.properties` vs `application.yml`

Both files configure Spring Boot properties, and Spring Boot loads both at startup:

| Feature | `application.properties` | `application.yml` |
| --- | --- | --- |
| Format | Flat `key=value` lines | Hierarchical indentation |
| Readability | Good for short/simple overrides | Cleaner for nested settings like `app.course.*` |
| Profile support | Separate files (`application-dev.properties`) | Separate files (`application-dev.yml`) or multi-doc YAML |

In this project:
- Primary configuration lives in `application.yml`, `application-dev.yml`, and `application-prod.yml`.
- `application.properties` holds only non-conflicting supplementary keys (`spring.main.banner-mode` and `info.app.owner`) so values are never duplicated or ambiguous.

---

## 9. Spring Profiles

**Spring profiles** allow the same application JAR to load different configurations depending on the target environment (`dev`, `prod`, etc.) without changing Java code.

- **Why separate `dev` and `prod`**: Development needs debug logs and lower/test limits on a local port, while production needs quieter logs, higher capacity settings, and its own port—without putting sensitive prod credentials in source control.
- **How overrides work**: Spring Boot always loads `application.yml` first, then overlays `application-<profile>.yml` on top. Any matching keys in the profile file override the common defaults.
- **How to activate a profile**: Pass `-Dspring-boot.run.profiles=<name>` with Maven, or `--spring.profiles.active=<name>` on the command line.

---

## 10. Dev vs Prod Differences

| Setting | Default (`application.yml`) | Dev (`application-dev.yml`) | Prod (`application-prod.yml`) |
| --- | --- | --- | --- |
| `spring.application.name` | `course-service` | `course-service-dev` | `course-service-prod` |
| `server.port` | `8080` | `8081` | `9090` |
| `app.course.app-name` | `Course Service` | `Course Service (DEV)` | `Course Service (PROD)` |
| `app.course.default-duration` | `30` | `15` | `45` |
| `app.course.max-courses` | `100` | `25` | `500` |
| Logging level (`com.hcl.courseservice`) | default (`INFO`) | `DEBUG` | `INFO` (root `WARN`) |
| `info.app.environment` | _(not set)_ | `development` | `production` |

---

## 11. Spring Boot Actuator

**Actuator** provides built-in HTTP endpoints to inspect and monitor a running Spring Boot application.

In `application.yml`, only two endpoints are exposed publicly:

- `/actuator/health` — shows whether the application is `UP`.
- `/actuator/info` — displays application metadata defined under `info.app.*`.

Other sensitive endpoints (`env`, `beans`, `shutdown`, etc.) remain disabled over HTTP by using `management.endpoints.web.exposure.include: health,info`.

---

## 12. Spring Boot DevTools

`spring-boot-devtools` improves local developer productivity by watching classpath files for changes and automatically restarting the application context faster than a full cold JVM restart. Because it is marked `<optional>true</optional>`, it is excluded automatically when packaging a production JAR.

---

## 13. Conditional Beans

`AppConfig.java` demonstrates conditional configuration using `@ConditionalOnClass` and `@ConditionalOnMissingBean`:

```java
@Configuration
@ConditionalOnClass(CourseProperties.class)
public class AppConfig {

    @Bean
    @ConditionalOnMissingBean(CourseNotice.class)
    public CourseNotice defaultCourseNotice(CourseProperties courseProperties) {
        return new CourseNotice("Welcome to " + courseProperties.getAppName());
    }
}
```

- `@ConditionalOnClass(CourseProperties.class)` ensures `AppConfig` is only evaluated when `CourseProperties` is present on the classpath.
- `@ConditionalOnMissingBean(CourseNotice.class)` ensures Spring creates the default `CourseNotice` bean only if no custom `CourseNotice` bean is already registered in the Spring context; otherwise it backs off automatically.

---

## 14. API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/courses` | Returns all available courses |
| `GET` | `/api/courses/{id}` | Returns a single course by ID, or `404 Not Found` |
| `GET` | `/api/courses/config` | Returns bound `CourseProperties` and `CourseNotice` values |
| `GET` | `/actuator/health` | Returns service health status |
| `GET` | `/actuator/info` | Returns basic application info |

---

## 15. How to Run the Project

From the `course-service` directory:

Run tests:

```bash
mvn test
```

Run with default configuration (`port 8080`):

```bash
mvn spring-boot:run
```

---

## 16. How to Switch Profiles

Run in **dev** profile (`port 8081`):

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Run in **prod** profile (`port 9090`):

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

---

## 17. How to Enable `--debug`

To inspect the Spring Boot auto-configuration conditions report at startup:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--debug
```

---

## 18. Expected API Responses

### `GET /api/courses`

```json
[
  {
    "id": 1,
    "name": "Java Fundamentals",
    "description": "Core Java syntax, OOP, collections, and exceptions",
    "duration": 20
  },
  {
    "id": 2,
    "name": "Spring Core",
    "description": "IoC container, dependency injection, and bean lifecycle",
    "duration": 15
  },
  {
    "id": 3,
    "name": "Spring Boot Fundamentals",
    "description": "Auto-configuration, starters, profiles, and actuator",
    "duration": 30
  },
  {
    "id": 4,
    "name": "REST APIs with Spring Web",
    "description": "Building JSON web endpoints using Spring MVC",
    "duration": 25
  }
]
```

### `GET /api/courses/1`

```json
{
  "id": 1,
  "name": "Java Fundamentals",
  "description": "Core Java syntax, OOP, collections, and exceptions",
  "duration": 20
}
```

### `GET /api/courses/config` (with `dev` profile on port `8081`)

```json
{
  "appName": "Course Service (DEV)",
  "defaultDuration": 15,
  "maxCourses": 25,
  "notice": "Welcome to Course Service (DEV)"
}
```

### `GET /actuator/health`

```json
{
  "status": "UP"
}
```

### `GET /actuator/info` (with `dev` profile)

```json
{
  "app": {
    "name": "course-service-dev",
    "description": "Course management service for Spring Boot fundamentals",
    "version": "1.0.0",
    "environment": "development",
    "owner": "HCL Training Day-26"
  }
}
```
