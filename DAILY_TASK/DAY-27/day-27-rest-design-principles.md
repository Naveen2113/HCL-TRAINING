# Day 27: REST Design Principles — LMS Backend

## 1. Objective

The objective of Day 27 is to study and apply core REST (Representational State Transfer) API design principles using the existing **Learning Management System (LMS) Backend** built with Java 17, Spring Boot 3.5.10, Spring Data JPA, Maven, and PostgreSQL.

This document covers:
- Inspecting all 9 implemented LMS modules and their 51 REST endpoints directly from the source code
- Documenting HTTP methods (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`), URLs, DTOs, validation rules, pagination/sorting/filtering, and RFC 9457 `ProblemDetail` status codes
- Explaining REST principles (resource naming, plural nouns, safe & idempotent methods, statelessness, versioning, status codes, and HATEOAS awareness) with concrete LMS examples
- Evaluating existing design choices and improvements separately from implemented behaviour
- Critiquing 10 poorly designed REST endpoints and providing standard corrections
- Designing a clean REST API for a School Library system as a practice exercise

---

## 2. Introduction

A RESTful API models an application around **resources** (nouns such as users, courses, modules, lessons, enrolments, assignments, submissions, and grades) rather than actions or RPC-style method names. Clients interact with those resources over HTTP using standard methods (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`), receive predictable representations (JSON), and interpret outcomes through standard HTTP status codes.

In this LMS Backend:
- All controllers live under `com.lms.backend.controller` and expose versioned endpoints prefixed with `/api/v1`.
- Requests and responses use Java `record` DTOs with Jakarta Bean Validation annotations (`@NotBlank`, `@NotNull`, `@Positive`, `@Email`, `@Size`, `@Min`, `@Max`, `@Pattern`, `@Future`, `@PositiveOrZero`).
- Collection endpoints return a uniform `PagedResponse<T>` wrapper containing `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`, `sortBy`, and `direction`.
- All errors are handled centrally by `GlobalExceptionHandler` (`@RestControllerAdvice`) and returned in RFC 9457 `ProblemDetail` format (`application/problem+json`) with `timestamp` and optional `validationErrors`.

---

## 3. Codebase Inspection Summary (Actual Implementation)

| # | Module | Controller | Base Path | Entity (Table) | Request DTOs | Response DTOs |
|---|--------|------------|-----------|----------------|--------------|---------------|
| 1 | Users | `UserController` | `/api/v1/users` | `AppUser` (`app_user`) | `CreateUserRequest`, `UpdateUserRequest`, `PatchUserRequest` | `UserResponse`, `PagedResponse<UserResponse>` |
| 2 | Courses | `CourseController` | `/api/v1/courses` | `Course` (`course`) | `CreateCourseRequest`, `UpdateCourseRequest`, `PatchCourseRequest` | `CourseResponse`, `PagedResponse<CourseResponse>` |
| 3 | Course Modules | `CourseModuleController` | `/api/v1/modules` | `CourseModule` (`course_module`) | `CreateModuleRequest`, `UpdateModuleRequest`, `PatchModuleRequest` | `ModuleResponse`, `PagedResponse<ModuleResponse>` |
| 4 | Lessons | `LessonController` | `/api/v1/lessons` | `Lesson` (`lesson`) | `CreateLessonRequest`, `UpdateLessonRequest`, `PatchLessonRequest` | `LessonResponse`, `PagedResponse<LessonResponse>` |
| 5 | Enrolments | `EnrolmentController` | `/api/v1/enrolments` | `Enrolment` (`enrolment`) | `CreateEnrolmentRequest`, `UpdateEnrolmentStatusRequest` | `EnrolmentResponse`, `PagedResponse<EnrolmentResponse>` |
| 6 | Lesson Progress | `LessonProgressController` | `/api/v1/progress` | `LessonProgress` (`lesson_progress`) | `MarkLessonProgressRequest` | `ProgressResponse`, `CourseProgressSummaryResponse`, `PagedResponse<ProgressResponse>` |
| 7 | Assignments | `AssignmentController` | `/api/v1/assignments` | `Assignment` (`assignment`) | `CreateAssignmentRequest`, `UpdateAssignmentRequest` | `AssignmentResponse`, `PagedResponse<AssignmentResponse>` |
| 8 | Submissions | `SubmissionController` | `/api/v1/submissions` | `Submission` (`submission`) | `CreateSubmissionRequest`, `UpdateSubmissionRequest` | `SubmissionResponse`, `PagedResponse<SubmissionResponse>` |
| 9 | Grades | `GradeController` | `/api/v1/grades` | `Grade` (`grade`) | `CreateGradeRequest`, `UpdateGradeRequest` | `GradeResponse`, `PagedResponse<GradeResponse>` |

### Shared Pagination, Sorting, and Validation Rules

- **Pagination (`PaginationUtils`)**:
  - `page`: zero-based integer, default `0`, minimum `0`.
  - `size`: integer, default `10`, minimum `1`, maximum `50` (`PaginationUtils.MAX_PAGE_SIZE = 50`).
  - `direction`: `"asc"` or `"desc"` (case-insensitive).
  - `sortBy`: validated per service against an `ALLOWED_SORT_FIELDS` allow-list; invalid values throw `InvalidOperationException` (`400 Bad Request`).
- **Path & Query Validation**:
  - Controllers are annotated with `@Validated`.
  - Resource IDs (`@PathVariable` and `@RequestParam` IDs) require `@Positive`, producing `400 Bad Request` (`ConstraintViolationException`) if `<= 0`.
  - Non-numeric path/query values or invalid enum values produce `400 Bad Request` via Spring's `TypeMismatchException` handling.
- **Enum Values**:
  - `UserRole`: `ADMIN`, `INSTRUCTOR`, `LEARNER`
  - `LessonType`: `VIDEO`, `ARTICLE`, `DOCUMENT`
  - `EnrolmentStatus`: `ACTIVE`, `COMPLETED`, `DROPPED`
  - `SubmissionStatus`: `SUBMITTED`, `GRADED`

---

## 4. Complete LMS REST API Design Table

All 51 existing endpoints across the 9 modules use the `/api/v1` prefix defined in each controller's `@RequestMapping`.

| Module | Resource | HTTP Method | URL | Request Body / Parameters | Success Response | Status Codes |
|--------|----------|-------------|-----|-----------------------------|------------------|--------------|
| **Users** | User | `POST` | `/api/v1/users` | Body: `CreateUserRequest` (`name`, `email`, `password`, `role`) | `UserResponse` + `Location` header | `201`, `400`, `409`, `415`, `500` |
| **Users** | User | `GET` | `/api/v1/users/{id}` | Path: `id` (`Long > 0`) | `UserResponse` | `200`, `400`, `404`, `500` |
| **Users** | Users | `GET` | `/api/v1/users` | Query: `role` (opt), `page=0`, `size=10`, `sortBy=id`, `direction=asc` | `PagedResponse<UserResponse>` | `200`, `400`, `500` |
| **Users** | User | `PUT` | `/api/v1/users/{id}` | Path: `id`; Body: `UpdateUserRequest` (`name`, `email`, `role`) | `UserResponse` | `200`, `400`, `404`, `409`, `415`, `500` |
| **Users** | User | `PATCH` | `/api/v1/users/{id}` | Path: `id`; Body: `PatchUserRequest` (opt `name`, `email`, `role`) | `UserResponse` | `200`, `400`, `404`, `409`, `415`, `500` |
| **Users** | User | `DELETE` | `/api/v1/users/{id}` | Path: `id` (`Long > 0`) | Empty body | `204`, `400`, `404`, `409`, `500` |
| **Courses** | Course | `POST` | `/api/v1/courses` | Body: `CreateCourseRequest` (`title`, `description`, `category`, `instructorId`) | `CourseResponse` + `Location` header | `201`, `400`, `404`, `415`, `500` |
| **Courses** | Course | `GET` | `/api/v1/courses/{id}` | Path: `id` (`Long > 0`) | `CourseResponse` | `200`, `400`, `404`, `500` |
| **Courses** | Courses | `GET` | `/api/v1/courses` | Query: `publishedOnly`, `instructorId`, `category`, `page=0`, `size=10`, `sortBy=title`, `direction=asc` | `PagedResponse<CourseResponse>` | `200`, `400`, `404`, `500` |
| **Courses** | Published Courses | `GET` | `/api/v1/courses/published` | Query: `category`, `page=0`, `size=10`, `sortBy=title`, `direction=asc` | `PagedResponse<CourseResponse>` | `200`, `400`, `500` |
| **Courses** | Course | `PUT` | `/api/v1/courses/{id}` | Path: `id`; Body: `UpdateCourseRequest` (`title`, `description`, `category`, `published`) | `CourseResponse` | `200`, `400`, `404`, `415`, `500` |
| **Courses** | Course | `PATCH` | `/api/v1/courses/{id}` | Path: `id`; Body: `PatchCourseRequest` (opt `title`, `description`, `category`, `published`) | `CourseResponse` | `200`, `400`, `404`, `415`, `500` |
| **Courses** | Course Publish | `PATCH` | `/api/v1/courses/{id}/publish` | Path: `id` (`Long > 0`); no body | `CourseResponse` | `200`, `400`, `404`, `500` |
| **Courses** | Course | `DELETE` | `/api/v1/courses/{id}` | Path: `id` (`Long > 0`) | Empty body | `204`, `400`, `404`, `500` |
| **Course Modules** | Module | `POST` | `/api/v1/modules` | Body: `CreateModuleRequest` (`courseId`, `title`, `description`, `moduleOrder`) | `ModuleResponse` + `Location` header | `201`, `400`, `404`, `415`, `500` |
| **Course Modules** | Module | `GET` | `/api/v1/modules/{id}` | Path: `id` (`Long > 0`) | `ModuleResponse` | `200`, `400`, `404`, `500` |
| **Course Modules** | Modules | `GET` | `/api/v1/modules` | Query: `courseId` (opt), `page=0`, `size=10`, `sortBy=moduleOrder`, `direction=asc` | `PagedResponse<ModuleResponse>` | `200`, `400`, `404`, `500` |
| **Course Modules** | Module | `PUT` | `/api/v1/modules/{id}` | Path: `id`; Body: `UpdateModuleRequest` (`title`, `description`, `moduleOrder`) | `ModuleResponse` | `200`, `400`, `404`, `415`, `500` |
| **Course Modules** | Module | `PATCH` | `/api/v1/modules/{id}` | Path: `id`; Body: `PatchModuleRequest` (opt `title`, `description`, `moduleOrder`) | `ModuleResponse` | `200`, `400`, `404`, `415`, `500` |
| **Course Modules** | Module | `DELETE` | `/api/v1/modules/{id}` | Path: `id` (`Long > 0`) | Empty body | `204`, `400`, `404`, `500` |
| **Lessons** | Lesson | `POST` | `/api/v1/lessons` | Body: `CreateLessonRequest` (`moduleId`, `title`, `description`, `content`, `lessonType`, `lessonOrder`, `duration`) | `LessonResponse` + `Location` header | `201`, `400`, `404`, `415`, `500` |
| **Lessons** | Lesson | `GET` | `/api/v1/lessons/{id}` | Path: `id` (`Long > 0`) | `LessonResponse` | `200`, `400`, `404`, `500` |
| **Lessons** | Lessons | `GET` | `/api/v1/lessons` | Query: `moduleId` (opt), `page=0`, `size=10`, `sortBy=lessonOrder`, `direction=asc` | `PagedResponse<LessonResponse>` | `200`, `400`, `404`, `500` |
| **Lessons** | Lesson | `PUT` | `/api/v1/lessons/{id}` | Path: `id`; Body: `UpdateLessonRequest` (`title`, `description`, `content`, `lessonType`, `lessonOrder`, `duration`) | `LessonResponse` | `200`, `400`, `404`, `415`, `500` |
| **Lessons** | Lesson | `PATCH` | `/api/v1/lessons/{id}` | Path: `id`; Body: `PatchLessonRequest` (opt `title`, `description`, `content`, `lessonType`, `lessonOrder`, `duration`) | `LessonResponse` | `200`, `400`, `404`, `415`, `500` |
| **Lessons** | Lesson | `DELETE` | `/api/v1/lessons/{id}` | Path: `id` (`Long > 0`) | Empty body | `204`, `400`, `404`, `500` |
| **Enrolments** | Enrolment | `POST` | `/api/v1/enrolments` | Body: `CreateEnrolmentRequest` (`learnerId`, `courseId`) | `EnrolmentResponse` + `Location` header | `201`, `400`, `404`, `409`, `415`, `500` |
| **Enrolments** | Enrolment | `GET` | `/api/v1/enrolments/{id}` | Path: `id` (`Long > 0`) | `EnrolmentResponse` | `200`, `400`, `404`, `500` |
| **Enrolments** | Enrolments | `GET` | `/api/v1/enrolments` | Query: `learnerId` (opt), `courseId` (opt), `page=0`, `size=10`, `sortBy=enrolledAt`, `direction=desc` | `PagedResponse<EnrolmentResponse>` | `200`, `400`, `404`, `500` |
| **Enrolments** | Enrolment Status | `PATCH` | `/api/v1/enrolments/{id}/status` | Path: `id`; Body: `UpdateEnrolmentStatusRequest` (`status`) | `EnrolmentResponse` | `200`, `400`, `404`, `415`, `500` |
| **Enrolments** | Enrolment | `DELETE` | `/api/v1/enrolments/{id}` | Path: `id` (`Long > 0`) | Empty body | `204`, `400`, `404`, `500` |
| **Lesson Progress** | Lesson Progress | `POST` | `/api/v1/progress` | Body: `MarkLessonProgressRequest` (`learnerId`, `lessonId`, `completed`) | `ProgressResponse` (+ `Location` on create) | `200`, `201`, `400`, `404`, `415`, `500` |
| **Lesson Progress** | Lesson Progress | `PUT` | `/api/v1/progress` | Body: `MarkLessonProgressRequest` (`learnerId`, `lessonId`, `completed`) | `ProgressResponse` | `200`, `400`, `404`, `415`, `500` |
| **Lesson Progress** | Lesson Progress List | `GET` | `/api/v1/progress` | Query: `learnerId` (req), `courseId` (opt), `page=0`, `size=10`, `sortBy=id`, `direction=asc` | `PagedResponse<ProgressResponse>` | `200`, `400`, `404`, `500` |
| **Lesson Progress** | Course Progress Summary | `GET` | `/api/v1/progress/summary` | Query: `learnerId` (req), `courseId` (req) | `CourseProgressSummaryResponse` | `200`, `400`, `404`, `500` |
| **Assignments** | Assignment | `POST` | `/api/v1/assignments` | Body: `CreateAssignmentRequest` (`courseId`, `title`, `description`, `deadline`, `maximumMarks`) | `AssignmentResponse` + `Location` header | `201`, `400`, `404`, `415`, `500` |
| **Assignments** | Assignment | `GET` | `/api/v1/assignments/{id}` | Path: `id` (`Long > 0`) | `AssignmentResponse` | `200`, `400`, `404`, `500` |
| **Assignments** | Assignments | `GET` | `/api/v1/assignments` | Query: `courseId` (opt), `page=0`, `size=10`, `sortBy=deadline`, `direction=asc` | `PagedResponse<AssignmentResponse>` | `200`, `400`, `404`, `500` |
| **Assignments** | Assignment | `PUT` | `/api/v1/assignments/{id}` | Path: `id`; Body: `UpdateAssignmentRequest` (`title`, `description`, `deadline`, `maximumMarks`) | `AssignmentResponse` | `200`, `400`, `404`, `415`, `500` |
| **Assignments** | Assignment | `DELETE` | `/api/v1/assignments/{id}` | Path: `id` (`Long > 0`) | Empty body | `204`, `400`, `404`, `500` |
| **Submissions** | Submission | `POST` | `/api/v1/submissions` | Body: `CreateSubmissionRequest` (`assignmentId`, `learnerId`, `submissionText`) | `SubmissionResponse` + `Location` header | `201`, `400`, `404`, `409`, `415`, `500` |
| **Submissions** | Submission | `GET` | `/api/v1/submissions/{id}` | Path: `id` (`Long > 0`) | `SubmissionResponse` | `200`, `400`, `404`, `500` |
| **Submissions** | Submissions | `GET` | `/api/v1/submissions` | Query: `assignmentId` (opt), `learnerId` (opt), `page=0`, `size=10`, `sortBy=submittedAt`, `direction=desc` | `PagedResponse<SubmissionResponse>` | `200`, `400`, `404`, `500` |
| **Submissions** | Submission | `PUT` | `/api/v1/submissions/{id}` | Path: `id`; Body: `UpdateSubmissionRequest` (`submissionText`) | `SubmissionResponse` | `200`, `400`, `404`, `415`, `500` |
| **Submissions** | Submission | `DELETE` | `/api/v1/submissions/{id}` | Path: `id` (`Long > 0`) | Empty body | `204`, `400`, `404`, `500` |
| **Grades** | Grade | `POST` | `/api/v1/grades` | Body: `CreateGradeRequest` (`submissionId`, `instructorId`, `marksObtained`, `feedback`) | `GradeResponse` + `Location` header | `201`, `400`, `404`, `409`, `415`, `500` |
| **Grades** | Grade | `GET` | `/api/v1/grades/{id}` | Path: `id` (`Long > 0`) | `GradeResponse` | `200`, `400`, `404`, `500` |
| **Grades** | Grade by Submission | `GET` | `/api/v1/grades/submission/{submissionId}` | Path: `submissionId` (`Long > 0`) | `GradeResponse` | `200`, `400`, `404`, `500` |
| **Grades** | Grades | `GET` | `/api/v1/grades` | Query: `instructorId` (opt), `learnerId` (opt), `page=0`, `size=10`, `sortBy=gradedAt`, `direction=desc` | `PagedResponse<GradeResponse>` | `200`, `400`, `404`, `500` |
| **Grades** | Grade | `PUT` | `/api/v1/grades/{id}` | Path: `id`; Body: `UpdateGradeRequest` (`marksObtained`, `feedback`) | `GradeResponse` | `200`, `400`, `404`, `415`, `500` |
| **Grades** | Grade | `DELETE` | `/api/v1/grades/{id}` | Path: `id` (`Long > 0`) | Empty body | `204`, `400`, `404`, `500` |

---

## 5. Module-by-Module Endpoint Details & Example Payloads

All examples below are derived directly from the actual DTO records and validation rules in `com.lms.backend.dto.*`.

### 5.1 Users (`/api/v1/users`)

1. **`POST /api/v1/users`** — Creates a new `ADMIN`, `INSTRUCTOR`, or `LEARNER` user. Normalizes email (trim + lowercase) and rejects duplicates (`409`). Returns `201 Created` with `Location: /api/v1/users/{id}`.
   - **Request (`CreateUserRequest`)**:
     ```json
     {
       "name": "Ananya Sharma",
       "email": "ananya.sharma@lms.example.com",
       "password": "Password@123",
       "role": "INSTRUCTOR"
     }
     ```
   - **Success Response (`201 Created` — `UserResponse`)**:
     ```json
     {
       "id": 1,
       "name": "Ananya Sharma",
       "email": "ananya.sharma@lms.example.com",
       "role": "INSTRUCTOR",
       "createdAt": "2026-12-17T10:15:30.123456",
       "updatedAt": "2026-12-17T10:15:30.123456"
     }
     ```
2. **`GET /api/v1/users/{id}`** — Fetches a single user by `id` (`200 OK`, or `404` if missing). Returns `UserResponse` (password is never exposed).
3. **`GET /api/v1/users`** — Lists users with pagination (`page`, `size`), sorting (`sortBy` in `id, name, email, role, createdAt`; `direction` `asc`/`desc`), and optional `role` filter (`ADMIN`, `INSTRUCTOR`, `LEARNER`).
   - **Success Response (`200 OK` — `PagedResponse<UserResponse>`)**:
     ```json
     {
       "content": [
         {
           "id": 1,
           "name": "Ananya Sharma",
           "email": "ananya.sharma@lms.example.com",
           "role": "INSTRUCTOR",
           "createdAt": "2026-12-17T10:15:30.123456",
           "updatedAt": "2026-12-17T10:15:30.123456"
         }
       ],
       "page": 0,
       "size": 10,
       "totalElements": 1,
       "totalPages": 1,
       "first": true,
       "last": true,
       "sortBy": "id",
       "direction": "asc"
     }
     ```
4. **`PUT /api/v1/users/{id}`** — Replaces user `name`, `email`, and `role` (`UpdateUserRequest`). Checks email uniqueness against other users (`409`). Returns `200 OK` with `UserResponse`.
   - **Request (`UpdateUserRequest`)**:
     ```json
     {
       "name": "Ananya Verma",
       "email": "ananya.verma@lms.example.com",
       "role": "INSTRUCTOR"
     }
     ```
5. **`PATCH /api/v1/users/{id}`** — Partially updates any subset of `name`, `email`, or `role` (`PatchUserRequest`). Non-null fields are validated (cannot be blank; email must be valid and unique). Returns `200 OK` with `UserResponse`.
   - **Request (`PatchUserRequest`)**:
     ```json
     {
       "name": "Ananya V."
     }
     ```
6. **`DELETE /api/v1/users/{id}`** — Deletes a user (`204 No Content`). If the user has dependent courses, enrolments, or submissions, PostgreSQL foreign keys trigger `DataIntegrityViolationException` (`409 Conflict`).

---

### 5.2 Courses (`/api/v1/courses`)

1. **`POST /api/v1/courses`** — Creates a new unpublished course (`published = false` by default). Verifies `instructorId` exists (`404`) and has role `INSTRUCTOR` or `ADMIN` (`400`). Returns `201 Created` + `Location`.
   - **Request (`CreateCourseRequest`)**:
     ```json
     {
       "title": "Spring Boot REST APIs",
       "description": "Build RESTful backends with Spring Boot and PostgreSQL.",
       "category": "Backend Development",
       "instructorId": 1
     }
     ```
   - **Success Response (`201 Created` — `CourseResponse`)**:
     ```json
     {
       "id": 1,
       "title": "Spring Boot REST APIs",
       "description": "Build RESTful backends with Spring Boot and PostgreSQL.",
       "category": "Backend Development",
       "instructorId": 1,
       "instructorName": "Ananya Sharma",
       "published": false,
       "createdAt": "2026-12-17T10:20:00",
       "updatedAt": "2026-12-17T10:20:00"
     }
     ```
2. **`GET /api/v1/courses/{id}`** — Returns `CourseResponse` for a single course (`200 OK`, or `404`).
3. **`GET /api/v1/courses`** — Lists courses using JPA `Specification` with combinable filters:
   - `publishedOnly=true` (filters `published == true`)
   - `instructorId` (validates instructor exists -> `404` if not found)
   - `category` (case-insensitive exact match)
   - Pagination (`page=0`, `size=10`), sorting (`sortBy=title` in `id, title, category, published, createdAt`; `direction=asc`).
4. **`GET /api/v1/courses/published`** — Convenience endpoint returning only published courses (`publishedOnly = true`), with optional `category` filter, pagination, and sorting.
5. **`PUT /api/v1/courses/{id}`** — Fully updates `title`, `description`, `category`, and `published` (`UpdateCourseRequest`). Returns `200 OK`.
   - **Request (`UpdateCourseRequest`)**:
     ```json
     {
       "title": "Spring Boot REST APIs (2026 Edition)",
       "description": "Updated syllabus with OpenAPI 3 and RFC 9457.",
       "category": "Backend Development",
       "published": true
     }
     ```
6. **`PATCH /api/v1/courses/{id}`** — Partially updates any non-null field (`PatchCourseRequest`). Returns `200 OK`.
   - **Request (`PatchCourseRequest`)**:
     ```json
     {
       "published": true
     }
     ```
7. **`PATCH /api/v1/courses/{id}/publish`** — Sets `published = true` on the course without a request body. Returns `200 OK` with `CourseResponse`.
8. **`DELETE /api/v1/courses/{id}`** — Deletes a course and cascades to its modules, enrolments, and assignments (`204 No Content`).

---

### 5.3 Course Modules (`/api/v1/modules`)

1. **`POST /api/v1/modules`** — Creates a module inside an existing course (`404` if `courseId` not found). `moduleOrder` must be `1..1000`. Returns `201 Created` + `Location`.
   - **Request (`CreateModuleRequest`)**:
     ```json
     {
       "courseId": 1,
       "title": "Module 1: REST Fundamentals",
       "description": "HTTP verbs, status codes, and URI design.",
       "moduleOrder": 1
     }
     ```
   - **Success Response (`201 Created` — `ModuleResponse`)**:
     ```json
     {
       "id": 1,
       "courseId": 1,
       "courseTitle": "Spring Boot REST APIs",
       "title": "Module 1: REST Fundamentals",
       "description": "HTTP verbs, status codes, and URI design.",
       "moduleOrder": 1
     }
     ```
2. **`GET /api/v1/modules/{id}`** — Fetches a module by ID (`200 OK`, or `404`).
3. **`GET /api/v1/modules`** — Lists modules with optional `courseId` filter (`404` if `courseId` does not exist), pagination (`page=0`, `size=10`), and sorting (`sortBy=moduleOrder` in `id, title, moduleOrder`; `direction=asc`).
4. **`PUT /api/v1/modules/{id}`** — Replaces `title`, `description`, and `moduleOrder` (`UpdateModuleRequest`). Returns `200 OK`.
5. **`PATCH /api/v1/modules/{id}`** — Partially updates `title`, `description`, or `moduleOrder` (`PatchModuleRequest`). Returns `200 OK`.
6. **`DELETE /api/v1/modules/{id}`** — Deletes the module and cascades to its lessons (`204 No Content`).

---

### 5.4 Lessons (`/api/v1/lessons`)

1. **`POST /api/v1/lessons`** — Creates a lesson in a module (`404` if `moduleId` not found). `lessonType` must be `VIDEO`, `ARTICLE`, or `DOCUMENT`; `lessonOrder` `1..1000`; `duration` `1..1440` minutes. Returns `201 Created` + `Location`.
   - **Request (`CreateLessonRequest`)**:
     ```json
     {
       "moduleId": 1,
       "title": "Idempotency in HTTP",
       "description": "Understanding GET, PUT, and DELETE idempotency.",
       "content": "An operation is idempotent if multiple identical requests leave the resource in the same state.",
       "lessonType": "ARTICLE",
       "lessonOrder": 1,
       "duration": 15
     }
     ```
   - **Success Response (`201 Created` — `LessonResponse`)**:
     ```json
     {
       "id": 1,
       "moduleId": 1,
       "moduleTitle": "Module 1: REST Fundamentals",
       "title": "Idempotency in HTTP",
       "description": "Understanding GET, PUT, and DELETE idempotency.",
       "content": "An operation is idempotent if multiple identical requests leave the resource in the same state.",
       "lessonType": "ARTICLE",
       "lessonOrder": 1,
       "duration": 15
     }
     ```
2. **`GET /api/v1/lessons/{id}`** — Returns `LessonResponse` (`200 OK`, or `404`).
3. **`GET /api/v1/lessons`** — Lists lessons with optional `moduleId` filter, pagination (`page=0`, `size=10`), and sorting (`sortBy=lessonOrder` in `id, title, lessonOrder, duration, lessonType`; `direction=asc`).
4. **`PUT /api/v1/lessons/{id}`** — Replaces all editable lesson fields (`UpdateLessonRequest`). Returns `200 OK`.
5. **`PATCH /api/v1/lessons/{id}`** — Partially updates selected lesson fields (`PatchLessonRequest`). Returns `200 OK`.
6. **`DELETE /api/v1/lessons/{id}`** — Deletes the lesson and its progress records (`204 No Content`).

---

### 5.5 Enrolments (`/api/v1/enrolments`)

1. **`POST /api/v1/enrolments`** — Enrols a `LEARNER` user into a `published` course with initial status `ACTIVE`. Rejects non-learners or unpublished courses (`400`), missing user/course (`404`), and duplicate enrolments (`409`). Returns `201 Created` + `Location`.
   - **Request (`CreateEnrolmentRequest`)**:
     ```json
     {
       "learnerId": 2,
       "courseId": 1
     }
     ```
   - **Success Response (`201 Created` — `EnrolmentResponse`)**:
     ```json
     {
       "id": 1,
       "learnerId": 2,
       "learnerName": "Rahul Nair",
       "learnerEmail": "rahul.nair@lms.example.com",
       "courseId": 1,
       "courseTitle": "Spring Boot REST APIs",
       "status": "ACTIVE",
       "enrolledAt": "2026-12-17T10:30:00"
     }
     ```
2. **`GET /api/v1/enrolments/{id}`** — Fetches an enrolment by ID (`200 OK`, or `404`).
3. **`GET /api/v1/enrolments`** — Lists enrolments with combinable optional `learnerId` and `courseId` filters, pagination (`page=0`, `size=10`), and sorting (`sortBy=enrolledAt` in `id, status, enrolledAt`; `direction=desc`).
4. **`PATCH /api/v1/enrolments/{id}/status`** — Updates enrolment status (`ACTIVE`, `COMPLETED`, `DROPPED`). Returns `200 OK`.
   - **Request (`UpdateEnrolmentStatusRequest`)**:
     ```json
     {
       "status": "COMPLETED"
     }
     ```
5. **`DELETE /api/v1/enrolments/{id}`** — Deletes the enrolment (`204 No Content`).

---

### 5.6 Lesson Progress (`/api/v1/progress`)

1. **`POST /api/v1/progress`** — Marks a lesson as completed or incomplete for an enrolled `LEARNER`. Returns `201 Created` (with `Location: /api/v1/progress?learnerId=...&courseId=...`) when creating a new progress record, or `200 OK` when updating an existing record.
   - **Request (`MarkLessonProgressRequest`)**:
     ```json
     {
       "learnerId": 2,
       "lessonId": 1,
       "completed": true
     }
     ```
   - **Success Response (`201 Created` or `200 OK` — `ProgressResponse`)**:
     ```json
     {
       "id": 1,
       "learnerId": 2,
       "learnerName": "Rahul Nair",
       "courseId": 1,
       "courseTitle": "Spring Boot REST APIs",
       "lessonId": 1,
       "lessonTitle": "Idempotency in HTTP",
       "completed": true,
       "completedAt": "2026-12-17T10:35:00"
     }
     ```
2. **`PUT /api/v1/progress`** — Idempotently creates or updates lesson progress using `MarkLessonProgressRequest` and always returns `200 OK` with `ProgressResponse`.
3. **`GET /api/v1/progress`** — Lists progress records for a **required** `learnerId`, with optional `courseId`, pagination (`page=0`, `size=10`), and sorting (`sortBy=id` in `id, completed, completedAt`; `direction=asc`).
4. **`GET /api/v1/progress/summary`** — Computes course completion stats for required `learnerId` and `courseId` (learner must have a non-`DROPPED` enrolment, otherwise `400`).
   - **Success Response (`200 OK` — `CourseProgressSummaryResponse`)**:
     ```json
     {
       "learnerId": 2,
       "learnerName": "Rahul Nair",
       "courseId": 1,
       "courseTitle": "Spring Boot REST APIs",
       "completedLessons": 1,
       "totalLessons": 4,
       "progressPercentage": 25.0
     }
     ```

---

### 5.7 Assignments (`/api/v1/assignments`)

1. **`POST /api/v1/assignments`** — Creates an assignment under an existing course (`404` if missing). `deadline` must be `@Future`; `maximumMarks` `1..1000`. Returns `201 Created` + `Location`.
   - **Request (`CreateAssignmentRequest`)**:
     ```json
     {
       "courseId": 1,
       "title": "Design a REST API Specification",
       "description": "Document resources, verbs, and status codes.",
       "deadline": "2026-12-31T23:59:00",
       "maximumMarks": 100
     }
     ```
   - **Success Response (`201 Created` — `AssignmentResponse`)**:
     ```json
     {
       "id": 1,
       "courseId": 1,
       "courseTitle": "Spring Boot REST APIs",
       "title": "Design a REST API Specification",
       "description": "Document resources, verbs, and status codes.",
       "deadline": "2026-12-31T23:59:00",
       "maximumMarks": 100,
       "createdAt": "2026-12-17T10:40:00"
     }
     ```
2. **`GET /api/v1/assignments/{id}`** — Fetches an assignment by ID (`200 OK`, or `404`).
3. **`GET /api/v1/assignments`** — Lists assignments with optional `courseId` filter, pagination (`page=0`, `size=10`), and sorting (`sortBy=deadline` in `id, title, deadline, maximumMarks, createdAt`; `direction=asc`).
4. **`PUT /api/v1/assignments/{id}`** — Replaces `title`, `description`, `deadline`, and `maximumMarks` (`UpdateAssignmentRequest`). Returns `200 OK`.
5. **`DELETE /api/v1/assignments/{id}`** — Deletes the assignment and cascades to submissions (`204 No Content`).

---

### 5.8 Submissions (`/api/v1/submissions`)

1. **`POST /api/v1/submissions`** — Submits an assignment for an enrolled `LEARNER` before the deadline (`400` if non-learner, not enrolled, or deadline passed; `409` if already submitted). Sets status to `SUBMITTED`. Returns `201 Created` + `Location`.
   - **Request (`CreateSubmissionRequest`)**:
     ```json
     {
       "assignmentId": 1,
       "learnerId": 2,
       "submissionText": "Submitted the OpenAPI specification and REST design table."
     }
     ```
   - **Success Response (`201 Created` — `SubmissionResponse`)**:
     ```json
     {
       "id": 1,
       "assignmentId": 1,
       "assignmentTitle": "Design a REST API Specification",
       "learnerId": 2,
       "learnerName": "Rahul Nair",
       "submissionText": "Submitted the OpenAPI specification and REST design table.",
       "submittedAt": "2026-12-17T10:45:00",
       "status": "SUBMITTED"
     }
     ```
2. **`GET /api/v1/submissions/{id}`** — Fetches a submission by ID (`200 OK`, or `404`).
3. **`GET /api/v1/submissions`** — Lists submissions with combinable optional `assignmentId` and `learnerId` filters, pagination (`page=0`, `size=10`), and sorting (`sortBy=submittedAt` in `id, submittedAt, status`; `direction=desc`).
4. **`PUT /api/v1/submissions/{id}`** — Updates `submissionText` (`UpdateSubmissionRequest`) if the submission has not been `GRADED` and the assignment deadline has not passed (`400` otherwise). Returns `200 OK`.
5. **`DELETE /api/v1/submissions/{id}`** — Deletes the submission and any linked grade (`204 No Content`).

---

### 5.9 Grades (`/api/v1/grades`)

1. **`POST /api/v1/grades`** — Grades a submission (`INSTRUCTOR` or `ADMIN` only). Validates `0 <= marksObtained <= assignment.maximumMarks` (`400`), rejects already-graded submissions (`409`), and updates the submission's status to `GRADED`. Returns `201 Created` + `Location`.
   - **Request (`CreateGradeRequest`)**:
     ```json
     {
       "submissionId": 1,
       "instructorId": 1,
       "marksObtained": 92,
       "feedback": "Clear resource naming and accurate status code mapping."
     }
     ```
   - **Success Response (`201 Created` — `GradeResponse`)**:
     ```json
     {
       "id": 1,
       "submissionId": 1,
       "assignmentId": 1,
       "assignmentTitle": "Design a REST API Specification",
       "learnerId": 2,
       "learnerName": "Rahul Nair",
       "instructorId": 1,
       "instructorName": "Ananya Sharma",
       "marksObtained": 92,
       "maximumMarks": 100,
       "feedback": "Clear resource naming and accurate status code mapping.",
       "gradedAt": "2026-12-17T10:50:00"
     }
     ```
2. **`GET /api/v1/grades/{id}`** — Fetches a grade by ID (`200 OK`, or `404`).
3. **`GET /api/v1/grades/submission/{submissionId}`** — Fetches the grade associated with a given `submissionId` (`200 OK`, or `404`).
4. **`GET /api/v1/grades`** — Lists grades with combinable optional `instructorId` and `learnerId` filters, pagination (`page=0`, `size=10`), and sorting (`sortBy=gradedAt` in `id, marksObtained, gradedAt`; `direction=desc`).
5. **`PUT /api/v1/grades/{id}`** — Updates `marksObtained` and `feedback` (`UpdateGradeRequest`), re-validating against `maximumMarks`. Returns `200 OK`.
6. **`DELETE /api/v1/grades/{id}`** — Deletes the grade and resets the parent submission's status back to `SUBMITTED` (`204 No Content`).

---

## 6. REST Design Principles (with LMS Project Examples)

### 6.1 Resource-Based URL Naming

REST URLs identify **resources** (nouns), not operations (verbs). The HTTP method already expresses the action being performed on the resource.

- **LMS examples**:
  - `GET /api/v1/courses/1` retrieves course 1 instead of `GET /api/v1/getCourse?id=1`.
  - `POST /api/v1/assignments` creates an assignment instead of `POST /api/v1/createAssignment`.
  - `DELETE /api/v1/users/5` deletes user 5 instead of `POST /api/v1/deleteUser`.

### 6.2 Why Plural Nouns Are Used

Plural nouns keep collection and item URLs consistent across an API:
- Collection URL: `/api/v1/courses` (represents the collection of all courses)
- Item URL: `/api/v1/courses/{id}` (represents one specific course inside that collection)

All main LMS controllers follow plural naming: `/api/v1/users`, `/api/v1/courses`, `/api/v1/modules`, `/api/v1/lessons`, `/api/v1/enrolments`, `/api/v1/assignments`, `/api/v1/submissions`, `/api/v1/grades` (with `/api/v1/progress` as an uncountable mass noun).

### 6.3 HTTP Methods: GET, POST, PUT, PATCH, and DELETE

| Method | Purpose | LMS Example |
|--------|---------|-------------|
| `GET` | Read a single resource or a filtered/paginated collection | `GET /api/v1/courses?publishedOnly=true&page=0&size=10` |
| `POST` | Create a new resource in a collection; server assigns ID and returns `Location` | `POST /api/v1/enrolments` -> `201 Created`, `Location: .../api/v1/enrolments/1` |
| `PUT` | Full replacement/update of an existing resource (or idempotent upsert) | `PUT /api/v1/assignments/1` with complete `UpdateAssignmentRequest` |
| `PATCH` | Partial update of specific fields without resending the full resource | `PATCH /api/v1/users/1` with `{"name": "Ananya V."}` or `PATCH /api/v1/enrolments/1/status` |
| `DELETE` | Remove an existing resource | `DELETE /api/v1/grades/1` -> `204 No Content` |

### 6.4 Safe HTTP Methods

A **safe** HTTP method does not modify server state (read-only semantics). Calling it never creates, updates, or deletes records.

- **Safe methods**: `GET`, `HEAD`, `OPTIONS`.
- **LMS examples**:
  - `GET /api/v1/users/1`
  - `GET /api/v1/progress/summary?learnerId=2&courseId=1`
  - `GET /api/v1/grades/submission/1`
  All `GET` methods in the LMS services run inside `@Transactional(readOnly = true)` and never mutate database rows.

### 6.5 Idempotent Methods

An **idempotent** method produces the same server state whether the same request is executed once or multiple times in a row (ignoring network retries).

| Method | Safe? | Idempotent? | LMS Behaviour |
|--------|-------|-------------|---------------|
| `GET` | Yes | Yes | `GET /api/v1/courses/1` returns the same course without side effects. |
| `PUT` | No | Yes | `PUT /api/v1/courses/1` with the same `UpdateCourseRequest` sets the exact same `title`, `description`, `category`, and `published` values on every retry. `PUT /api/v1/progress` sets `completed` to the same boolean for `(learnerId, lessonId)` without creating duplicate rows. |
| `DELETE` | No | Yes (in REST state semantics) | Deleting `/api/v1/modules/1` removes module 1; retrying leaves module 1 absent (first call returns `204`, subsequent calls return `404 Resource Not Found`). |
| `POST` | No | No | `POST /api/v1/users` or `POST /api/v1/courses` creates a new resource with a new auto-generated ID (`POST /api/v1/users` returns `409 Conflict` on duplicate email, while `POST /api/v1/courses` creates another course record). |
| `PATCH` | No | Not guaranteed (depends on payload) | `PATCH /api/v1/courses/1` with `{"published": true}` happens to be idempotent because setting a field to a constant value is repeatable, though `PATCH` in general (e.g., increment operations) is not required by HTTP to be idempotent. |

### 6.6 Statelessness

Statelessness means the server stores **no client session state** between requests. Every HTTP request must carry all information required to understand and process it (resource IDs, query filters, pagination parameters, request JSON, and in secured APIs, auth tokens).

- **LMS examples**:
  - `GET /api/v1/progress/summary?learnerId=2&courseId=1` does not rely on a "currently logged-in learner" or "last viewed course" in an HTTP session; both `learnerId` and `courseId` are passed explicitly in the request.
  - `GET /api/v1/courses?publishedOnly=true&page=1&size=10&sortBy=title&direction=asc` passes the exact page index, page size, sort order, and filters on every request instead of storing cursor state on the server.
  - `POST /api/v1/grades` supplies both `submissionId` and `instructorId` explicitly in the JSON payload.

### 6.7 API Versioning

API versioning lets backend teams evolve payloads or behaviour without breaking existing clients.

- **Actual project mapping**: Every controller in this LMS backend uses **URI path versioning** with `/api/v1/...` (e.g., `/api/v1/users`, `/api/v1/courses`, `/api/v1/grades`).
- **Why it helps**: If a future `v2` changes `CourseResponse` or introduces breaking validation rules, `/api/v1/...` clients continue working while new clients migrate to `/api/v2/...`.

### 6.8 HTTP Status Codes

Status codes communicate the outcome in three main ranges:
- `2xx` (Success): `200 OK`, `201 Created`, `204 No Content`
- `4xx` (Client Error): `400 Bad Request`, `404 Not Found`, `405 Method Not Allowed`, `409 Conflict`, `415 Unsupported Media Type`
- `5xx` (Server Error): `500 Internal Server Error`

In this project, errors return `application/problem+json` via `GlobalExceptionHandler`:
```json
{
  "type": "about:blank",
  "title": "Validation Failed",
  "status": 400,
  "detail": "Validation failed for request body",
  "instance": "/api/v1/users",
  "timestamp": "2026-12-17T10:15:30.123Z",
  "validationErrors": {
    "email": "Email must be a valid email address"
  }
}
```

### 6.9 HATEOAS Awareness

HATEOAS (Hypermedia as the Engine of Application State) is the REST constraint where responses include hypermedia links (`_links`) telling clients which actions or related resources are available next (for example, `self`, `next`, `prev`, `modules`, `enrolments`).

- **Current LMS status**: The LMS backend does **not** use Spring HATEOAS (`RepresentationModel`); it returns clean JSON DTOs and `PagedResponse<T>` metadata, plus a `Location` header on `201 Created` responses (which is a basic form of hypermedia).
- **Conceptual HATEOAS example** (not implemented in current project, shown for awareness):
  ```json
  {
    "id": 1,
    "title": "Spring Boot REST APIs",
    "published": false,
    "_links": {
      "self": { "href": "/api/v1/courses/1" },
      "modules": { "href": "/api/v1/modules?courseId=1" },
      "publish": { "href": "/api/v1/courses/1/publish" }
    }
  }
  ```

---

## 7. Existing LMS Design Review (Implemented vs. Recommended Improvements)

The codebase already follows many strong REST practices (plural nouns, `/api/v1` versioning, `201` with `Location`, `204` on `DELETE`, `PagedResponse`, RFC 9457 `ProblemDetail`). However, code inspection reveals a few design inconsistencies in the current implementation:

| Area in Existing Code | Observation | Recommended Improvement (Not Currently Implemented) |
|-----------------------|-------------|--------------------------------------------------------|
| `POST /api/v1/progress` vs `PUT /api/v1/progress` | `POST /api/v1/progress` performs an upsert (`201` or `200`) and sets `Location` to a query URL (`/api/v1/progress?learnerId=...&courseId=...`), overlapping with `PUT /api/v1/progress`. | Use `PUT /api/v1/learners/{learnerId}/lessons/{lessonId}/progress` for idempotent upsert, or `GET /api/v1/progress/{id}` + `DELETE /api/v1/progress/{id}` for standard resource addressing. |
| `GET /api/v1/courses/published` | Duplicates `GET /api/v1/courses?publishedOnly=true` with identical pagination, sorting, and `category` filtering. | Keep `GET /api/v1/courses?publishedOnly=true` as the single filtered collection endpoint. |
| `PATCH /api/v1/courses/{id}/publish` | Uses a verb (`publish`) in the URL even though `PATCH /api/v1/courses/{id}` already accepts `{"published": true}`. | Use `PATCH /api/v1/courses/{id}` with `{"published": true}` so state changes stay resource-oriented. |
| `GET /api/v1/grades/submission/{submissionId}` | Uses a singular noun (`submission`) in a nested lookup path. | Prefer `GET /api/v1/grades?submissionId={id}` or `GET /api/v1/submissions/{submissionId}/grade`. |
| Partial updates (`PATCH`) | Supported on Users, Courses, Modules, and Lessons, but missing on Assignments, Submissions, and Grades. | Add `PATCH /api/v1/assignments/{id}`, `PATCH /api/v1/submissions/{id}`, and `PATCH /api/v1/grades/{id}` for consistency. |
| Security & Auth | Caller passes `instructorId` / `learnerId` in payloads; role mismatches return `400 Bad Request` (`InvalidOperationException`). | Add stateless JWT authentication so identity comes from the token and role/ownership errors return `401 Unauthorized` or `403 Forbidden`. |

---

## 8. Critique of 10 Badly Designed Endpoints

| # | Bad Endpoint | Problem | Correct REST Endpoint | HTTP Method | Reason |
|---|--------------|---------|-----------------------|-------------|--------|
| 1 | `GET /deleteBook?id=5` | Uses `GET` (a safe method) to delete data, puts verb `delete` in URL, and passes ID in query string. | `/api/v1/books/5` | `DELETE` | `GET` must never mutate state; `DELETE` expresses removal and `{id}` identifies the resource in the path. |
| 2 | `GET /getAllUsers` | Includes verb `getAll` in the URL (RPC-style naming). | `/api/v1/users` | `GET` | `GET` on a plural collection noun already means "retrieve users", supporting pagination and filtering cleanly. |
| 3 | `POST /updateCourse` | Uses `POST` (create semantics) with a verb `update` in the URL and no course ID in the path. | `/api/v1/courses/{id}` | `PUT` or `PATCH` | `PUT` (full update) or `PATCH` (partial update) on `/courses/{id}` clearly targets the specific course resource. |
| 4 | `GET /createAssignment` | Uses `GET` to create a resource and puts verb `create` in the URL. | `/api/v1/assignments` | `POST` | Creating a resource mutates state, so `POST` must be used with the payload in the request body and `201 Created` returned. |
| 5 | `POST /deleteUser` | Uses `POST` instead of `DELETE`, embeds verb `delete` in the URL, and lacks the user ID in the path. | `/api/v1/users/{id}` | `DELETE` | `DELETE /api/v1/users/{id}` follows HTTP semantics, is idempotent in state, and returns `204 No Content`. |
| 6 | `GET /getStudentById?id=10` | Uses verb `get...ById`, singular noun `Student`, and query param for a primary identifier. | `/api/v1/students/10` (or `/api/v1/users/10` in LMS) | `GET` | Primary resource identifiers belong in the path under a plural noun; query params are reserved for filtering, sorting, and pagination. |
| 7 | `POST /api/v1/enrolments/enrollStudent` | Mixes noun `enrolments` with verb `enrollStudent` and duplicates the action already expressed by `POST`. | `/api/v1/enrolments` | `POST` | Posting `{ "learnerId": 2, "courseId": 1 }` to `/api/v1/enrolments` creates a new enrolment resource cleanly. |
| 8 | `GET /api/v1/courses/getModulesByCourseId?courseId=1` | Puts a method name (`getModulesByCourseId`) in the path instead of modeling modules as a resource. | `/api/v1/modules?courseId=1` (or `/api/v1/courses/1/modules`) | `GET` | Filtering the `/modules` collection with `?courseId=1` (as implemented in this LMS) or nesting under `/courses/1/modules` stays resource-oriented. |
| 9 | `POST /api/v1/grades/submitGrade` | Appends verb `submitGrade` to the `/grades` collection. | `/api/v1/grades` | `POST` | `POST /api/v1/grades` with `CreateGradeRequest` already represents creating a grade for a submission. |
| 10 | `GET /api/v1/lessons/markComplete?lessonId=3` | Uses `GET` for a state-changing write and puts the action `markComplete` in the URL. | `/api/v1/progress` (with `{ "learnerId": 2, "lessonId": 3, "completed": true }`) | `PUT` | Marking progress modifies state and should be an idempotent `PUT` (or `PATCH`) with JSON payload rather than a `GET` action URL. |

---

## 9. School Library API Design Exercise

To practice REST design outside the LMS domain, below is a REST API specification for a **School Library System** covering **Books**, **Students**, **Authors**, **Borrowings**, and **Returns**.

### Design Notes
- All endpoints use `/api/v1` and plural resource nouns (`/books`, `/students`, `/authors`, `/borrowings`, `/returns`).
- **Borrowings** represent active/historical loan records (`BORROWED`, `RETURNED`, `OVERDUE`), while **Returns** represent return transactions linked to a `borrowingId` (returning a book creates a return record and transitions the linked borrowing to `RETURNED`).
- List endpoints support pagination (`page`, `size`), sorting (`sortBy`, `direction`), and resource-specific query filters.
- Creating a resource returns `201 Created` with a `Location` header; deleting returns `204 No Content`; business conflicts (e.g., borrowing an out-of-stock book or returning an already-returned borrowing) return `409 Conflict`.

### School Library REST API Table

| Resource | HTTP Method | URL | Request Body / Parameters | Success Response | Status Codes |
|----------|-------------|-----|-----------------------------|------------------|--------------|
| **Authors** | `POST` | `/api/v1/authors` | Body: `{"name": "Joshua Bloch", "nationality": "American"}` | `{"id": 1, "name": "Joshua Bloch", "nationality": "American"}` + `Location` | `201`, `400`, `409`, `415`, `500` |
| **Authors** | `GET` | `/api/v1/authors` | Query: `name` (opt), `page=0`, `size=10`, `sortBy=name`, `direction=asc` | `PagedResponse<AuthorResponse>` | `200`, `400`, `500` |
| **Authors** | `GET` | `/api/v1/authors/{id}` | Path: `id` | `{"id": 1, "name": "Joshua Bloch", "nationality": "American"}` | `200`, `400`, `404`, `500` |
| **Authors** | `PUT` | `/api/v1/authors/{id}` | Path: `id`; Body: `{"name": "Joshua Bloch", "nationality": "US"}` | Updated `AuthorResponse` | `200`, `400`, `404`, `415`, `500` |
| **Authors** | `DELETE` | `/api/v1/authors/{id}` | Path: `id` | Empty body | `204`, `400`, `404`, `409`, `500` |
| **Books** | `POST` | `/api/v1/books` | Body: `{"title": "Effective Java", "isbn": "978-0134685991", "authorId": 1, "totalCopies": 5}` | `{"id": 10, "title": "Effective Java", "isbn": "978-0134685991", "authorId": 1, "totalCopies": 5, "availableCopies": 5}` + `Location` | `201`, `400`, `404`, `409`, `415`, `500` |
| **Books** | `GET` | `/api/v1/books` | Query: `authorId`, `availableOnly`, `title`, `page=0`, `size=10`, `sortBy=title`, `direction=asc` | `PagedResponse<BookResponse>` | `200`, `400`, `500` |
| **Books** | `GET` | `/api/v1/books/{id}` | Path: `id` | `BookResponse` | `200`, `400`, `404`, `500` |
| **Books** | `PUT` | `/api/v1/books/{id}` | Path: `id`; Body: full `BookRequest` | Updated `BookResponse` | `200`, `400`, `404`, `409`, `415`, `500` |
| **Books** | `PATCH` | `/api/v1/books/{id}` | Path: `id`; Body: `{"totalCopies": 6}` | Updated `BookResponse` | `200`, `400`, `404`, `415`, `500` |
| **Books** | `DELETE` | `/api/v1/books/{id}` | Path: `id` | Empty body | `204`, `400`, `404`, `409`, `500` |
| **Students** | `POST` | `/api/v1/students` | Body: `{"name": "Karthik R", "rollNumber": "CS2026-014", "email": "karthik@school.edu", "grade": "10-A"}` | `StudentResponse` + `Location` | `201`, `400`, `409`, `415`, `500` |
| **Students** | `GET` | `/api/v1/students` | Query: `grade`, `page=0`, `size=10`, `sortBy=name`, `direction=asc` | `PagedResponse<StudentResponse>` | `200`, `400`, `500` |
| **Students** | `GET` | `/api/v1/students/{id}` | Path: `id` | `StudentResponse` | `200`, `400`, `404`, `500` |
| **Students** | `PUT` | `/api/v1/students/{id}` | Path: `id`; Body: full `StudentRequest` | Updated `StudentResponse` | `200`, `400`, `404`, `409`, `415`, `500` |
| **Students** | `PATCH` | `/api/v1/students/{id}` | Path: `id`; Body: `{"grade": "11-A"}` | Updated `StudentResponse` | `200`, `400`, `404`, `415`, `500` |
| **Students** | `DELETE` | `/api/v1/students/{id}` | Path: `id` | Empty body | `204`, `400`, `404`, `409`, `500` |
| **Borrowings** | `POST` | `/api/v1/borrowings` | Body: `{"studentId": 3, "bookId": 10, "dueDate": "2026-12-31"}` | `{"id": 101, "studentId": 3, "bookId": 10, "borrowedAt": "2026-12-17T11:00:00", "dueDate": "2026-12-31", "status": "BORROWED"}` + `Location` | `201`, `400`, `404`, `409`, `415`, `500` |
| **Borrowings** | `GET` | `/api/v1/borrowings` | Query: `studentId`, `bookId`, `status`, `page=0`, `size=10`, `sortBy=borrowedAt`, `direction=desc` | `PagedResponse<BorrowingResponse>` | `200`, `400`, `500` |
| **Borrowings** | `GET` | `/api/v1/borrowings/{id}` | Path: `id` | `BorrowingResponse` | `200`, `400`, `404`, `500` |
| **Borrowings** | `PATCH` | `/api/v1/borrowings/{id}` | Path: `id`; Body: `{"dueDate": "2027-01-07"}` | Updated `BorrowingResponse` | `200`, `400`, `404`, `409`, `415`, `500` |
| **Borrowings** | `DELETE` | `/api/v1/borrowings/{id}` | Path: `id` | Empty body | `204`, `400`, `404`, `409`, `500` |
| **Returns** | `POST` | `/api/v1/returns` | Body: `{"borrowingId": 101, "conditionNote": "Good condition"}` | `{"id": 55, "borrowingId": 101, "returnedAt": "2026-12-24T14:20:00", "fineAmount": 0.0, "conditionNote": "Good condition"}` + `Location` | `201`, `400`, `404`, `409`, `415`, `500` |
| **Returns** | `GET` | `/api/v1/returns` | Query: `borrowingId`, `studentId`, `page=0`, `size=10`, `sortBy=returnedAt`, `direction=desc` | `PagedResponse<ReturnResponse>` | `200`, `400`, `500` |
| **Returns** | `GET` | `/api/v1/returns/{id}` | Path: `id` | `ReturnResponse` | `200`, `400`, `404`, `500` |

---

## 10. Idempotency & Statelessness Walkthrough (LMS Examples)

### Idempotent Example (`PUT /api/v1/grades/1`)
Suppose an instructor sends:
```json
{
  "marksObtained": 88,
  "feedback": "Good explanation of HTTP methods."
}
```
- **Call 1**: Updates grade `1` to `88` marks and returns `200 OK`.
- **Call 2 (retry after timeout)**: Sets grade `1` to `88` marks with the same feedback and returns `200 OK`.
- **Result**: No duplicate `Grade` row is created and the database state is identical after 1 or N calls.

### Non-Idempotent Example (`POST /api/v1/courses`)
Suppose an instructor sends `POST /api/v1/courses` twice because of a client retry:
- **Call 1**: Creates course `id = 10` (`201 Created`, `Location: /api/v1/courses/10`).
- **Call 2**: Creates a second course `id = 11` (`201 Created`, `Location: /api/v1/courses/11`), because `Course` does not have a uniqueness constraint on `(title, instructor_id)`.

### Statelessness Example (`GET /api/v1/progress`)
```http
GET /api/v1/progress?learnerId=2&courseId=1&page=0&size=10&sortBy=id&direction=asc
```
The server does not remember any prior request from learner `2`. Every parameter needed to filter, sort, and paginate the response is self-contained in the request URL.

---

## 11. HTTP Status Code Reference Table (Implemented in LMS Backend)

| Status Code | Meaning | When Returned in LMS Backend | Handler / Source |
|-------------|---------|------------------------------|------------------|
| `200 OK` | Request succeeded | All `GET`, `PUT`, `PATCH` endpoints, and `POST /api/v1/progress` when updating an existing progress row | Controllers |
| `201 Created` | Resource created | `POST` endpoints on Users, Courses, Modules, Lessons, Enrolments, Assignments, Submissions, Grades, and `POST /api/v1/progress` on new record (includes `Location` header) | Controllers |
| `204 No Content` | Resource deleted | All `DELETE /{id}` endpoints (Users, Courses, Modules, Lessons, Enrolments, Assignments, Submissions, Grades) | Controllers |
| `400 Bad Request` | Invalid input or business rule failure | DTO `@Valid` failures (`MethodArgumentNotValidException`), path/query constraint violations (`ConstraintViolationException`), malformed JSON (`HttpMessageNotReadableException`), invalid sort/page/role/deadline/marks (`InvalidOperationException`), missing required query param, type mismatch | `GlobalExceptionHandler` |
| `404 Not Found` | Resource does not exist | Missing user, course, module, lesson, enrolment, assignment, submission, or grade (`ResourceNotFoundException`) | `GlobalExceptionHandler` |
| `405 Method Not Allowed` | HTTP method not supported on URL | e.g., `DELETE /api/v1/progress` or `PATCH /api/v1/grades/1` | `ResponseEntityExceptionHandler` |
| `409 Conflict` | Duplicate or integrity conflict | Duplicate email, duplicate enrolment, duplicate submission, already-graded submission (`DuplicateResourceException`), or FK constraint violation on delete (`DataIntegrityViolationException`) | `GlobalExceptionHandler` |
| `415 Unsupported Media Type` | Missing or wrong `Content-Type` | Sending non-`application/json` payload to `POST`, `PUT`, or `PATCH` endpoints with `consumes = MediaType.APPLICATION_JSON_VALUE` | `ResponseEntityExceptionHandler` |
| `500 Internal Server Error` | Unexpected server failure | Unhandled runtime exceptions (`Exception`) | `GlobalExceptionHandler` |

---

## 12. Final Learning Summary

- **Resources over verbs**: Modelling `/api/v1/users`, `/api/v1/courses`, `/api/v1/enrolments`, `/api/v1/submissions`, and `/api/v1/grades` around plural nouns keeps endpoints predictable and intuitive.
- **Method semantics matter**: Choosing `GET` (safe & idempotent), `POST` (create), `PUT` (idempotent full update/upsert), `PATCH` (partial update), and `DELETE` (remove) prevents accidental side effects and supports safe client retries.
- **Consistent contracts reduce client friction**: Using `PagedResponse<T>` for collections, `Location` headers for `201 Created`, and RFC 9457 `ProblemDetail` for errors gives every module a uniform API experience.
- **Reviewing real code reveals subtle improvements**: Even well-structured Spring Boot APIs benefit from auditing redundant routes (`/courses/published`), verb-like sub-resources (`/courses/{id}/publish`), and missing `PATCH` handlers.
