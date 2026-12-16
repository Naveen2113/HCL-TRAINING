# LMS Bean Planning Document (`LMS_BEAN_PLANNING.md`)

> **Scope Note:** This document is a **Spring Core & Dependency Injection architecture plan** for the future Learning Management System (LMS). No database operations or LMS implementation code are included in Day-25. Every dependency injection example strictly uses **Constructor Injection**.

---

## 1. LMS Project Overview

- **Application:** Learning Management System (LMS)
- **User Roles:** `Admin`, `Instructor`, `Learner`
- **Main Modules:**
  - **M1. Auth & User** (`auth-service`)
  - **M2. Course Catalog** (`course-service`)
  - **M3. Enrolment & Progress** (`learning-service`)
  - **M4. Assignments & Grading** (`learning-service`)
  - **M5. Certificates & Analytics** (`learning-service`)
- **Core Features:**
  - `Course → Module → Lesson` hierarchy
  - Course creation and publishing
  - Learner enrolment and lesson progress tracking
  - Assignment creation, submission, grading, and feedback
  - Quizzes and discussion threads
  - Completion certificates and instructor analytics

---

## 2. Planned Spring Beans by Category

### Category 1: Controller Beans (`@RestController`)

- **What these beans do:** Expose REST API endpoints for the LMS frontend/clients, validate incoming HTTP requests, enforce role-based access boundaries (`Admin`, `Instructor`, `Learner`), and delegate business operations to Service beans.
- **Annotation used:** `@RestController` (a specialization of `@Controller` + `@ResponseBody`, which itself is a `@Component`).
- **Who depends on them:** Spring MVC's `DispatcherServlet` routes incoming HTTP requests to controller beans (controllers sit at the top of the dependency tree; services do not depend on controllers).
- **How constructor injection connects them:** Each Controller declares its required Service bean(s) as `private final` fields and receives them through its constructor.

| Controller Bean | Module | Primary Responsibility | Injected Service Dependency (Constructor) |
|---|---|---|---|
| `AuthController` | M1 | Handles login, registration, token refresh, and logout endpoints. | `AuthService` |
| `UserController` | M1 | Manages user profiles, roles, and account status (`Admin` / self). | `UserService` |
| `CourseController` | M2 | Handles course creation, updates, publishing, and catalog listing. | `CourseService` |
| `ModuleController` | M2 | Manages modules inside a course (`Course → Module`). | `ModuleService` |
| `LessonController` | M2 | Manages lessons inside a module (`Module → Lesson`) and rendering requests. | `LessonService` |
| `EnrolmentController` | M3 | Handles learner course enrolments and enrolment status queries. | `EnrolmentService` |
| `ProgressController` | M3 | Records lesson completion and retrieves learner course progress. | `ProgressService` |
| `AssignmentController` | M4 | Allows instructors to create, update, and publish assignments. | `AssignmentService` |
| `SubmissionController` | M4 | Allows learners to submit assignments and instructors to view submissions. | `SubmissionService` |
| `GradeController` | M4 | Triggers grading, feedback entry, and grade retrieval. | `GradingService` |
| `CertificateController` | M5 | Triggers certificate issuance and downloads/verifies completion certificates. | `CertificateService` |
| `AnalyticsController` | M5 | Exposes instructor dashboards, completion rates, and quiz/grade summaries. | `AnalyticsService` |

---

### Category 2: Service Beans (`@Service`)

- **What these beans do:** Encapsulate all LMS business rules, validations, workflow orchestration (e.g., verifying enrolment before tracking progress or issuing certificates), and coordinate Repository, Strategy, and Helper beans.
- **Annotation used:** `@Service` (stereotype specialization of `@Component`).
- **Who depends on them:** Controller beans depend directly on Service beans; some Service beans also depend on lower-level domain Services (e.g., `CertificateService` consulting `ProgressService`, or `EnrolmentService` calling `NotificationService`).
- **How constructor injection connects them:** Each Service declares `private final` dependencies on its Repository beans, Strategy beans, or Helper/Factory beans and receives them via a single constructor.

| Service Bean | Module | Primary Responsibility | Injected Dependencies (Constructor) |
|---|---|---|---|
| `AuthService` | M1 | Validates credentials, issues auth tokens, and registers accounts. | `UserRepository`, `NotificationService` |
| `UserService` | M1 | Updates user profiles, role assignments, and user lookups. | `UserRepository` |
| `CourseService` | M2 | Creates, updates, validates, and publishes courses. | `CourseRepository`, `NotificationService` |
| `ModuleService` | M2 | Orders and manages modules belonging to a course. | `ModuleRepository`, `CourseRepository` |
| `LessonService` | M2 | Manages lesson metadata and uses rendering factory to prepare lesson views. | `LessonRepository`, `ModuleRepository`, `LessonRendererFactory` |
| `EnrolmentService` | M3 | Enrols learners in published courses and checks duplicate enrolments. | `EnrolmentRepository`, `CourseRepository`, `UserRepository`, `NotificationService` |
| `ProgressService` | M3 | Marks lessons completed and computes overall course completion percentage. | `LessonProgressRepository`, `EnrolmentRepository`, `ProgressCalculator` |
| `AssignmentService` | M4 | Creates and manages assignments tied to courses/lessons. | `AssignmentRepository`, `CourseRepository` |
| `SubmissionService` | M4 | Validates and stores learner assignment submissions. | `SubmissionRepository`, `AssignmentRepository`, `EnrolmentRepository`, `NotificationService` |
| `GradingService` | M4 | Calculates scores using a `GradingStrategy`, saves grades, and notifies learners. | `GradeRepository`, `SubmissionRepository`, `GradingStrategy`, `NotificationService` |
| `CertificateService` | M5 | Verifies 100% completion, generates certificates, and persists certificate records. | `CertificateRepository`, `EnrolmentRepository`, `ProgressCalculator`, `CertificateGenerator`, `NotificationService` |
| `AnalyticsService` | M5 | Aggregates enrolment, completion, and grading metrics for instructors. | `EnrolmentRepository`, `LessonProgressRepository`, `GradeRepository`, `CourseRepository` |

---

### Category 3: Repository Beans (`@Repository`)

- **What these beans do:** Provide data-access operations (CRUD and custom queries) for each LMS domain entity and translate persistence exceptions into Spring's `DataAccessException` hierarchy.
- **Annotation used:** `@Repository` (or Spring Data JPA repository interfaces registered automatically by Spring Data).
- **Who depends on them:** Service beans depend on Repository beans to read and persist domain state.
- **How constructor injection connects them:** Service beans accept Repository interfaces/classes as `private final` constructor parameters so Spring injects the concrete repository proxy/implementation at startup.

| Repository Bean | Module | Entity / Data Managed | Primary Dependent Services |
|---|---|---|---|
| `UserRepository` | M1 | User accounts, credentials, and roles (`Admin`, `Instructor`, `Learner`). | `AuthService`, `UserService`, `EnrolmentService` |
| `CourseRepository` | M2 | Courses, publish status, and instructor ownership. | `CourseService`, `ModuleService`, `EnrolmentService`, `AssignmentService`, `AnalyticsService` |
| `ModuleRepository` | M2 | Course modules and module ordering. | `ModuleService`, `LessonService` |
| `LessonRepository` | M2 | Lessons, lesson types (`VIDEO`, `TEXT`, `PDF`), and content metadata. | `LessonService` |
| `EnrolmentRepository` | M3 | Learner-to-course enrolments and enrolment timestamps. | `EnrolmentService`, `ProgressService`, `SubmissionService`, `CertificateService`, `AnalyticsService` |
| `LessonProgressRepository` | M3 | Per-learner lesson completion records. | `ProgressService`, `AnalyticsService` |
| `AssignmentRepository` | M4 | Assignment definitions, due dates, and max points/rubric metadata. | `AssignmentService`, `SubmissionService` |
| `SubmissionRepository` | M4 | Learner assignment submissions and uploaded artifact references. | `SubmissionService`, `GradingService` |
| `GradeRepository` | M4 | Computed scores, instructor feedback, and grading timestamps. | `GradingService`, `AnalyticsService` |
| `CertificateRepository` | M5 | Issued completion certificates and verification codes. | `CertificateService` |

---

### Category 4: Strategy Beans (`@Component` + `@Primary` / `@Qualifier`)

- **What these beans do:** Implement interchangeable algorithms/behaviors behind clean Java interfaces (Strategy Pattern) for grading assignments and rendering different lesson media formats.
- **Annotation used:** `@Component("meaningfulBeanName")` on concrete implementations, combined with `@Primary` on the default strategy and `@Qualifier` when a caller needs a specific strategy.
- **Who depends on them:**
  - `GradingService` depends on `GradingStrategy`.
  - `LessonRendererFactory` depends on `LessonRenderer` implementations (`VideoLessonRenderer`, `TextLessonRenderer`, `PdfLessonRenderer`).
- **How constructor injection connects them:**
  - `GradingService` injects `GradingStrategy` via constructor (receiving the `@Primary` default or a specific implementation via `@Qualifier`).
  - `LessonRendererFactory` injects `List<LessonRenderer>` (or `Map<String, LessonRenderer>` / qualified `LessonRenderer` beans) via constructor so Spring automatically supplies all registered renderer beans.

| Bean / Interface | Role | Annotation(s) | Dependent Class |
|---|---|---|---|
| `GradingStrategy` | Interface defining `calculateGrade(SubmissionData)` | *(Interface — no annotation)* | `GradingService` |
| `PointsGradingStrategy` | Default numeric points-based grading calculation | `@Component("pointsGradingStrategy")`, `@Primary` | `GradingService` |
| `RubricGradingStrategy` | Weighted rubric-criteria grading calculation | `@Component("rubricGradingStrategy")` | `GradingService` (via `@Qualifier`) |
| `LessonRenderer` | Interface defining `supports(LessonType)` and `render(Lesson)` | *(Interface — no annotation)* | `LessonRendererFactory` |
| `VideoLessonRenderer` | Prepares streaming metadata and player payload for video lessons | `@Component("videoLessonRenderer")`, `@Primary` | `LessonRendererFactory` |
| `TextLessonRenderer` | Formats Markdown/HTML body for reading lessons | `@Component("textLessonRenderer")` | `LessonRendererFactory` |
| `PdfLessonRenderer` | Prepares document viewer URLs and page metadata for PDF lessons | `@Component("pdfLessonRenderer")` | `LessonRendererFactory` |

---

### Category 5: Other Helper / Factory / Builder Beans

- **What these beans do:** Encapsulate specialized cross-cutting or reusable domain utilities—factory selection, fluent object construction, document/PDF generation, progress math, and notifications—so Services stay focused and clean.
- **Annotation used:** `@Component` (for stateless factories/calculators), `@Component` + `@Scope("prototype")` (for stateful builders like `CertificateBuilder`), `@Service` (for `NotificationService`), and `@Configuration` + `@Bean` when wrapping external PDF/template libraries inside `CertificateGenerator`.
- **Who depends on them:**
  - `LessonService` depends on `LessonRendererFactory`.
  - `CertificateService` depends on `CertificateGenerator`.
  - `CertificateGenerator` depends on `CertificateBuilder` (or requests a fresh prototype instance).
  - `ProgressService` and `CertificateService` depend on `ProgressCalculator`.
  - `AuthService`, `CourseService`, `EnrolmentService`, `SubmissionService`, `GradingService`, and `CertificateService` depend on `NotificationService`.
- **How constructor injection connects them:** Each consuming Service receives these helper beans through its constructor as `private final` fields. (If `CertificateBuilder` is `@Scope("prototype")`, `CertificateGenerator` can inject `ObjectProvider<CertificateBuilder>` via constructor to obtain a fresh builder per certificate.)

| Bean Name | Annotation & Scope | Responsibility | Dependent Class(es) |
|---|---|---|---|
| `LessonRendererFactory` | `@Component` (singleton) | Selects the matching `LessonRenderer` bean for a lesson's content type. | `LessonService` |
| `CertificateBuilder` | `@Component` + `@Scope("prototype")` | Builds a stateful certificate payload (learner name, course title, date, serial ID) per issuance. | `CertificateGenerator` |
| `CertificateGenerator` | `@Component` (singleton) | Orchestrates `CertificateBuilder` and renders the final downloadable certificate output. | `CertificateService` |
| `ProgressCalculator` | `@Component` (singleton) | Computes completion percentage from total lessons vs completed lessons. | `ProgressService`, `CertificateService` |
| `NotificationService` | `@Service` (singleton) | Sends LMS notifications (enrolment confirmation, submission receipt, grade published, certificate issued). | `AuthService`, `CourseService`, `EnrolmentService`, `SubmissionService`, `GradingService`, `CertificateService` |

---

## 3. Dependency Injection Examples for LMS (Constructor Injection Only)

### Example 1: `CourseController` Injecting `CourseService`

```java
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    public CourseResponse createCourse(CreateCourseRequest request) {
        return courseService.createCourse(request);
    }
}
```

### Example 2: `CourseService` Injecting `CourseRepository`

```java
@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public CourseResponse createCourse(CreateCourseRequest request) {
        // Validate request and delegate persistence to CourseRepository
        return courseRepository.saveCourse(request);
    }
}
```

### Example 3: `GradingService` Injecting `GradingStrategy` (with `@Qualifier` / `@Primary`)

```java
// Default strategy marked @Primary
@Component("pointsGradingStrategy")
@Primary
public class PointsGradingStrategy implements GradingStrategy {
    @Override
    public GradeResult calculateGrade(SubmissionData submission) {
        // Points-based calculation
        return new GradeResult(submission.getRawScore(), "Graded by points");
    }
}

// Alternative strategy selected explicitly with @Qualifier when needed
@Component("rubricGradingStrategy")
public class RubricGradingStrategy implements GradingStrategy {
    @Override
    public GradeResult calculateGrade(SubmissionData submission) {
        // Rubric criteria calculation
        return new GradeResult(submission.getWeightedScore(), "Graded by rubric");
    }
}

@Service
public class GradingService {

    private final GradeRepository gradeRepository;
    private final GradingStrategy gradingStrategy;

    // @Qualifier overrides @Primary when rubric grading is explicitly required;
    // omitting @Qualifier automatically injects PointsGradingStrategy (@Primary).
    public GradingService(
            GradeRepository gradeRepository,
            @Qualifier("rubricGradingStrategy") GradingStrategy gradingStrategy) {
        this.gradeRepository = gradeRepository;
        this.gradingStrategy = gradingStrategy;
    }

    public GradeResult gradeSubmission(SubmissionData submission) {
        GradeResult result = gradingStrategy.calculateGrade(submission);
        return gradeRepository.saveResult(result);
    }
}
```

### Example 4: `LessonRendererFactory` Selecting the Appropriate `LessonRenderer`

Spring automatically injects **all** `LessonRenderer` beans (`VideoLessonRenderer`, `TextLessonRenderer`, `PdfLessonRenderer`) into `List<LessonRenderer>` via constructor injection.

```java
@Component
public class LessonRendererFactory {

    private final List<LessonRenderer> renderers;

    public LessonRendererFactory(List<LessonRenderer> renderers) {
        this.renderers = renderers;
    }

    public LessonRenderer getRenderer(LessonType type) {
        return renderers.stream()
                .filter(renderer -> renderer.supports(type))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported lesson type: " + type));
    }
}
```

### Example 5: `CertificateService` Injecting `CertificateGenerator`

```java
@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final ProgressCalculator progressCalculator;
    private final CertificateGenerator certificateGenerator;

    public CertificateService(
            CertificateRepository certificateRepository,
            ProgressCalculator progressCalculator,
            CertificateGenerator certificateGenerator) {
        this.certificateRepository = certificateRepository;
        this.progressCalculator = progressCalculator;
        this.certificateGenerator = certificateGenerator;
    }

    public CertificateDocument issueCertificate(String learnerId, String courseId) {
        if (!progressCalculator.isCourseCompleted(learnerId, courseId)) {
            throw new IllegalStateException("Learner has not completed 100% of the course.");
        }
        CertificateDocument document = certificateGenerator.generate(learnerId, courseId);
        return certificateRepository.saveCertificate(document);
    }
}
```

---

## 4. How `@Primary` and `@Qualifier` Resolve Multiple Implementations in the LMS

When an interface has two or more implementations in the Spring `ApplicationContext`, Spring throws a `NoUniqueBeanDefinitionException` unless ambiguity is resolved. The LMS uses `@Primary` and `@Qualifier` together as follows:

1. **Setting Safe Defaults with `@Primary`:**
   - `PointsGradingStrategy` is annotated with `@Primary` so any service injecting `GradingStrategy` without a qualifier automatically gets standard points-based grading.
   - `VideoLessonRenderer` can be marked `@Primary` if a fallback/default `LessonRenderer` is injected directly by type.
   - Similarly, in notifications, `EmailNotificationSender` (or `SMSNotificationSender`) can be marked `@Primary` as the default channel for `NotificationService`.

2. **Explicit Selection with `@Qualifier`:**
   - Whenever a service needs a non-default implementation, it adds `@Qualifier("<beanName>")` on the constructor parameter:
     - `@Qualifier("rubricGradingStrategy")` in a rubric-specific grading flow overrides `@Primary` (`PointsGradingStrategy`).
     - `@Qualifier("pdfLessonRenderer")` or `@Qualifier("textLessonRenderer")` selects a specific renderer directly if a controller/service does not go through `LessonRendererFactory`.
     - `@Qualifier("emailNotificationSender")` in `CertificateService` guarantees certificate PDFs are emailed even if SMS is the `@Primary` channel for OTP alerts.

3. **Dynamic Selection with `List<Interface>` + Factory:**
   - For runtime choices driven by database/user data (such as a lesson's `LessonType` being `VIDEO`, `TEXT`, or `PDF`), `LessonRendererFactory` injects `List<LessonRenderer>` via constructor injection and selects the right bean dynamically without hardcoding `if/else` object creation.
