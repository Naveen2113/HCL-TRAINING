# DAY-24 — Assessment 2: SQL Checkpoint

## Assessment Objective

This practical SQL assessment evaluates core relational database design and querying skills on a **Learning Management System (LMS)** database using **MySQL 8.0+**:

1. Database schema and table creation
2. Normalisation (1NF, 2NF, 3NF)
3. SQL Joins (`INNER JOIN`, `LEFT JOIN`, multi-table joins)
4. Aggregate functions (`COUNT`, `SUM`, `AVG`, `MIN`, `MAX`)
5. `GROUP BY` and `HAVING`
6. Subqueries (scalar and correlated `NOT EXISTS`)
7. Constraints (`PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `NOT NULL`, `CHECK`, `DEFAULT`)
8. Transactions and ACID properties (`START TRANSACTION`, `COMMIT`, `ROLLBACK`)

---

## Database Overview

The `lms_db` database models a normalized Learning Management System across **13 tables**:

| # | Table | Purpose |
|---|-------|---------|
| 1 | `roles` | Defines platform roles (`ADMIN`, `INSTRUCTOR`, `LEARNER`) |
| 2 | `users` | Stores user accounts linked to a role |
| 3 | `courses` | Catalog of courses taught by instructors |
| 4 | `modules` | Ordered curriculum sections within a course |
| 5 | `lessons` | Ordered learning units (`VIDEO`, `ARTICLE`, `LAB`, `SLIDES`) inside a module |
| 6 | `enrollments` | Learner course registrations, fees paid, and status |
| 7 | `assignments` | Coursework tasks with due dates and max scores |
| 8 | `submissions` | Learner assignment submissions, statuses, and grades |
| 9 | `quizzes` | Course assessments with total and passing marks |
| 10 | `questions` | Individual questions belonging to a quiz |
| 11 | `quiz_attempts` | Learner quiz attempts, scores, and pass outcomes |
| 12 | `lesson_progress` | Per-learner completion tracking for each lesson |
| 13 | `certificates` | Official completion certificates tied to completed enrollments |

### Normalisation Highlights (3NF)
- **Roles separated from Users**: Role descriptions live in `roles` rather than repeating per user.
- **No redundant learner/course columns in `certificates`**: `certificates` references `enrollment_id` (unique FK), since `learner_id` and `course_id` are already functionally determined by `enrollment_id`.
- **Composite uniqueness**: `(course_id, module_order)`, `(module_id, lesson_order)`, `(learner_id, course_id)`, `(assignment_id, learner_id)`, `(quiz_id, learner_id, attempt_number)`, and `(learner_id, lesson_id)` prevent duplicate structural or transactional records.

---

## Table Relationships

| Parent Table | Child Table | Relationship | Foreign Key & Rule |
|---|---|---|---|
| `roles` | `users` | 1 : N | `users.role_id -> roles.role_id` (`ON DELETE RESTRICT`) |
| `users` (instructor) | `courses` | 1 : N | `courses.instructor_id -> users.user_id` (`ON DELETE RESTRICT`) |
| `courses` | `modules` | 1 : N | `modules.course_id -> courses.course_id` (`ON DELETE CASCADE`) |
| `modules` | `lessons` | 1 : N | `lessons.module_id -> modules.module_id` (`ON DELETE CASCADE`) |
| `users` (learner) | `enrollments` | 1 : N | `enrollments.learner_id -> users.user_id` (`ON DELETE CASCADE`) |
| `courses` | `enrollments` | 1 : N | `enrollments.course_id -> courses.course_id` (`ON DELETE CASCADE`) |
| `courses` | `assignments` | 1 : N | `assignments.course_id -> courses.course_id` (`ON DELETE CASCADE`) |
| `assignments` | `submissions` | 1 : N | `submissions.assignment_id -> assignments.assignment_id` (`ON DELETE CASCADE`) |
| `users` (learner) | `submissions` | 1 : N | `submissions.learner_id -> users.user_id` (`ON DELETE CASCADE`) |
| `courses` | `quizzes` | 1 : N | `quizzes.course_id -> courses.course_id` (`ON DELETE CASCADE`) |
| `quizzes` | `questions` | 1 : N | `questions.quiz_id -> quizzes.quiz_id` (`ON DELETE CASCADE`) |
| `quizzes` | `quiz_attempts` | 1 : N | `quiz_attempts.quiz_id -> quizzes.quiz_id` (`ON DELETE CASCADE`) |
| `users` (learner) | `quiz_attempts` | 1 : N | `quiz_attempts.learner_id -> users.user_id` (`ON DELETE CASCADE`) |
| `users` (learner) | `lesson_progress` | 1 : N | `lesson_progress.learner_id -> users.user_id` (`ON DELETE CASCADE`) |
| `lessons` | `lesson_progress` | 1 : N | `lesson_progress.lesson_id -> lessons.lesson_id` (`ON DELETE CASCADE`) |
| `enrollments` | `certificates` | 1 : 0..1 | `certificates.enrollment_id -> enrollments.enrollment_id` (`UNIQUE`, `ON DELETE CASCADE`) |

---

## How to Execute

Run the scripts in strict dependency order inside **MySQL 8.0+**:

### 1. Execute `schema.sql`
Creates `lms_db` and all 13 tables with constraints.
```bash
mysql -u root -p < schema.sql
```

### 2. Execute `seed.sql`
Populates sample roles, users, courses, modules, lessons, enrollments, assignments, submissions, quizzes, questions, quiz attempts, lesson progress, and certificates.
```bash
mysql -u root -p lms_db < seed.sql
```

### 3. Execute `queries.sql`
Runs all 10 business queries, constraint checks, and ACID transaction demonstrations.
```bash
mysql -u root -p lms_db < queries.sql
```

> **Note:** Question 10 commits a new enrollment for `Divya Patel` (`learner_id = 10`) in `PY-105` (`course_id = 3`). If you wish to re-run `queries.sql` from a clean baseline, re-run `schema.sql` and `seed.sql` first.

---

## Summary of the 10 Business Questions

1. **Affordable Entry-Level Courses (`SELECT`, `WHERE`, `IN`, `ORDER BY`)**: Filters published beginner/intermediate courses priced below `3000.00` ordered by price ascending.
2. **Active & Completed Enrollments (`INNER JOIN`)**: Joins `enrollments`, `users`, and `courses` to audit non-dropped registrations.
3. **Catalog Enrollment Coverage (`LEFT JOIN`, `COUNT`, `GROUP BY`)**: Lists all courses including `SYS-401` which has `0` enrollments.
4. **Certification Issuance Report (5-Table `INNER JOIN`)**: Joins `certificates`, `enrollments`, `courses`, and `users` twice (as `learner` and `instructor`).
5. **Course Revenue & Fee Metrics (`COUNT`, `SUM`, `AVG`, `MIN`, `MAX`, `GROUP BY`)**: Computes all five core aggregates per enrolled course.
6. **Top-Performing Instructors (`GROUP BY`, `HAVING`)**: Filters instructors whose courses earned at least `5000.00` total revenue and `>= 3` enrollments.
7. **Above-Average Quiz Performers (Scalar Subquery + `HAVING`)**: Compares each learner's average quiz percentage score against the overall platform average (`77.18%`).
8. **Learners with Incomplete Lessons & No Certificate (Multi-Table `JOIN` + `NOT EXISTS` Subquery)**: Identifies active enrollments having incomplete lessons and no certificate issued yet.
9. **Database Constraint Verification (`INFORMATION_SCHEMA` + Transaction Boundary Test + Negative Cases)**: Inspects defined constraints, validates a boundary `0.00`-fee row inside a rolled-back transaction, and documents negative `UNIQUE`, `CHECK`, `FOREIGN KEY`, and `NOT NULL` tests.
10. **Atomic Enrollment Processing (`START TRANSACTION`, `ROLLBACK`, `COMMIT`)**: Demonstrates rolling back a cancelled enrollment and atomically committing a valid enrollment paired with initial lesson progress.

---

## Expected Results & Verification Instructions

After executing `schema.sql` and `seed.sql`:
- **Total tables created:** 13
- **Seed counts:** 3 roles, 10 users, 5 courses, 10 modules, 14 lessons, 10 enrollments, 5 assignments, 9 submissions, 4 quizzes, 10 questions, 10 quiz attempts, 12 lesson progress rows, 3 certificates.
- **Query highlights:**
  - **Q1** returns 3 courses (`PY-105`, `SQL-101`, `JAVA-201`).
  - **Q2** returns 9 enrollments (excludes the 1 `DROPPED` enrollment).
  - **Q3** returns all 5 courses, with `SYS-401` showing `0` enrollments.
  - **Q4** returns 3 issued certificates (`Arjun Mehta`, `Sneha Iyer`, `Karthik Reddy`).
  - **Q5** returns 4 enrolled courses (`SQL-101` revenue `7796.00`, `JAVA-201` revenue `7247.00`, `CLOUD-301` revenue `3499.00`, `PY-105` revenue `2998.00`).
  - **Q6** returns 2 instructors (`Dr. Rajesh Nair` with `10794.00` / 6 enrollments, `Priya Menon` with `7247.00` / 3 enrollments).
  - **Q7** returns 2 learners (`Arjun Mehta` at `93.50%`, `Sneha Iyer` at `88.28%`).
  - **Q8** returns 3 incomplete lesson rows across 2 active learners (`Karthik Reddy` and `Meera Krishnan`).
  - **Q9** lists all constraints from `information_schema.table_constraints` and verifies a `0.00` boundary row cleanly rolls back. To test negative rejections, uncomment the individual `INSERT` statements in section `9c` and run them one by one.
  - **Q10** confirms `ROLLBACK` leaves `Divya Patel` with 0 enrollments in `CLOUD-301`, and `COMMIT` persists her `PY-105` enrollment alongside her initial `lesson_progress` row.
