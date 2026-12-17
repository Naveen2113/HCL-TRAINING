# Day-27: REST Design Principles

## Objective

To understand REST API design principles and learn how to design APIs using proper HTTP methods, resource-based URLs, and HTTP status codes.

## Topics Covered

- REST API fundamentals
- HTTP methods: GET, POST, PUT, PATCH, DELETE
- Resource-based URL naming
- HTTP status codes
- Safe and idempotent methods
- Statelessness
- API versioning
- HATEOAS basics
- Request and response structure

## Practical Work

### 1. LMS Backend API Design

Prepared a REST API design table for my Learning Management System (LMS) project.

The documentation covers nine modules:

1. Users
2. Courses
3. Course Modules
4. Lessons
5. Enrolments
6. Lesson Progress
7. Assignments
8. Submissions
9. Grades

A total of 51 existing API endpoints were reviewed and documented.

### 2. Badly Designed Endpoint Corrections

Reviewed 10 poorly designed API endpoints and corrected them using REST conventions.

Example:

| Bad Design | Correct Design |
|---|---|
| GET /deleteBook?id=5 | DELETE /api/v1/books/5 |
| GET /getAllUsers | GET /api/v1/users |
| POST /updateCourse | PUT /api/v1/courses/{id} |
| GET /createAssignment | POST /api/v1/assignments |

### 3. School Library API Design

Designed REST API endpoints for a school library system covering:

- Books
- Students
- Authors
- Borrowings
- Returns

Included HTTP methods, request examples, response examples, and status codes.

## HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 422 | Unprocessable Content |
| 500 | Internal Server Error |

## Files Included

```text
DAY-27/
├── README.md
└── day-27-rest-design-principles.md
```

## Learning Outcome

Through this assignment, I learned how to design REST APIs using appropriate HTTP methods and status codes. I also understood resource naming, idempotency, statelessness, and API versioning.

I applied these concepts to my LMS Backend project and reviewed its existing API endpoints to identify possible design improvements.

---

**Assignment:** Day-27 – REST Design Principles  
**Training:** HCL Java Full Stack Development