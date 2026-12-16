-- ============================================================================
-- DAY-24 — ASSESSMENT 2: SQL CHECKPOINT
-- File: queries.sql
-- Purpose: 10 trainer-style LMS business queries covering filtering, joins,
--          aggregates, GROUP BY/HAVING, subqueries, constraints, and ACID
--          transactions.
-- Execution Order: Run after schema.sql and seed.sql
-- ============================================================================

USE lms_db;

-- ============================================================================
-- Question 1:
-- Business Question: Retrieve all published beginner or intermediate courses
-- priced below 3000.00, sorted from lowest to highest price, so the marketing
-- team can promote affordable entry-level offerings.
-- Purpose: Demonstrates basic SELECT, WHERE filtering with IN/AND, and ORDER BY.
-- ============================================================================
SELECT
    course_code,
    title,
    category,
    difficulty_level,
    price
FROM courses
WHERE is_published = TRUE
  AND difficulty_level IN ('BEGINNER', 'INTERMEDIATE')
  AND price < 3000.00
ORDER BY price ASC;


-- ============================================================================
-- Question 2:
-- Business Question: Display all active and completed course enrollments along
-- with the learner's name, email, course code, course title, fee paid, and
-- enrollment date for the operations audit team.
-- Purpose: Demonstrates INNER JOIN across enrollments, users, and courses.
-- ============================================================================
SELECT
    e.enrollment_id,
    u.full_name AS learner_name,
    u.email AS learner_email,
    c.course_code,
    c.title AS course_title,
    e.enrolled_at,
    e.amount_paid,
    e.enrollment_status
FROM enrollments AS e
INNER JOIN users AS u
    ON e.learner_id = u.user_id
INNER JOIN courses AS c
    ON e.course_id = c.course_id
WHERE e.enrollment_status IN ('ACTIVE', 'COMPLETED')
ORDER BY e.enrolled_at ASC;


-- ============================================================================
-- Question 3:
-- Business Question: List every course in the catalog—including unpublished or
-- newly launched courses—with its current enrollment count so curriculum leads
-- can identify courses that have zero enrollments.
-- Purpose: Demonstrates LEFT JOIN with COUNT and GROUP BY to preserve courses
--          without matching enrollment rows.
-- ============================================================================
SELECT
    c.course_id,
    c.course_code,
    c.title AS course_title,
    c.is_published,
    COUNT(e.enrollment_id) AS total_enrollments
FROM courses AS c
LEFT JOIN enrollments AS e
    ON c.course_id = e.course_id
GROUP BY
    c.course_id,
    c.course_code,
    c.title,
    c.is_published
ORDER BY total_enrollments ASC, c.course_code ASC;


-- ============================================================================
-- Question 4:
-- Business Question: Generate an official certification report listing each
-- certificate code, issue date, final grade, learner name, course title, and
-- course instructor name.
-- Purpose: Demonstrates a multiple-table INNER JOIN across five tables using
--          distinct aliases for learners and instructors from the users table.
-- ============================================================================
SELECT
    cert.certificate_code,
    cert.issued_date,
    cert.final_grade,
    learner.full_name AS learner_name,
    c.course_code,
    c.title AS course_title,
    instructor.full_name AS instructor_name
FROM certificates AS cert
INNER JOIN enrollments AS e
    ON cert.enrollment_id = e.enrollment_id
INNER JOIN users AS learner
    ON e.learner_id = learner.user_id
INNER JOIN courses AS c
    ON e.course_id = c.course_id
INNER JOIN users AS instructor
    ON c.instructor_id = instructor.user_id
ORDER BY cert.issued_date ASC;


-- ============================================================================
-- Question 5:
-- Business Question: Produce a course-level enrollment and fee summary showing
-- total enrollments, total revenue collected, average fee paid, minimum fee,
-- and maximum fee for each enrolled course.
-- Purpose: Demonstrates all five aggregate functions (COUNT, SUM, AVG, MIN,
--          MAX) combined with INNER JOIN and GROUP BY.
-- ============================================================================
SELECT
    c.course_code,
    c.title AS course_title,
    COUNT(e.enrollment_id) AS enrollment_count,
    SUM(e.amount_paid) AS total_revenue,
    ROUND(AVG(e.amount_paid), 2) AS avg_fee_paid,
    MIN(e.amount_paid) AS min_fee_paid,
    MAX(e.amount_paid) AS max_fee_paid
FROM courses AS c
INNER JOIN enrollments AS e
    ON c.course_id = e.course_id
GROUP BY
    c.course_id,
    c.course_code,
    c.title
ORDER BY total_revenue DESC;


-- ============================================================================
-- Question 6:
-- Business Question: Identify instructors whose courses have generated at least
-- 5000.00 in total enrollment revenue and attracted 3 or more enrollments to
-- determine eligibility for the quarterly teaching excellence incentive.
-- Purpose: Demonstrates GROUP BY and HAVING with multiple aggregate conditions.
-- ============================================================================
SELECT
    inst.user_id AS instructor_id,
    inst.full_name AS instructor_name,
    COUNT(DISTINCT c.course_id) AS courses_with_enrollments,
    COUNT(e.enrollment_id) AS total_enrollments,
    SUM(e.amount_paid) AS total_revenue
FROM users AS inst
INNER JOIN courses AS c
    ON inst.user_id = c.instructor_id
INNER JOIN enrollments AS e
    ON c.course_id = e.course_id
GROUP BY
    inst.user_id,
    inst.full_name
HAVING SUM(e.amount_paid) >= 5000.00
   AND COUNT(e.enrollment_id) >= 3
ORDER BY total_revenue DESC;


-- ============================================================================
-- Question 7:
-- Business Question: Find learners whose average quiz percentage score across
-- all their quiz attempts exceeds the overall platform average quiz percentage.
-- Purpose: Demonstrates a scalar subquery inside HAVING combined with JOIN,
--          AVG, and GROUP BY.
-- ============================================================================
SELECT
    u.user_id AS learner_id,
    u.full_name AS learner_name,
    COUNT(qa.attempt_id) AS total_attempts,
    ROUND(AVG((qa.score / q.total_marks) * 100), 2) AS avg_percentage_score
FROM quiz_attempts AS qa
INNER JOIN quizzes AS q
    ON qa.quiz_id = q.quiz_id
INNER JOIN users AS u
    ON qa.learner_id = u.user_id
GROUP BY
    u.user_id,
    u.full_name
HAVING AVG((qa.score / q.total_marks) * 100) > (
    SELECT AVG((qa2.score / q2.total_marks) * 100)
    FROM quiz_attempts AS qa2
    INNER JOIN quizzes AS q2
        ON qa2.quiz_id = q2.quiz_id
)
ORDER BY avg_percentage_score DESC;


-- ============================================================================
-- Question 8:
-- Business Question: Identify active enrolled learners who still have
-- incomplete lessons and have not yet received a certificate for that
-- enrollment, so academic advisors can follow up with reminders.
-- Purpose: Demonstrates a multi-table JOIN paired with a correlated NOT EXISTS
--          subquery.
-- ============================================================================
SELECT
    u.full_name AS learner_name,
    u.email AS learner_email,
    c.course_code,
    l.title AS incomplete_lesson,
    lp.completion_percent,
    lp.last_accessed_at
FROM lesson_progress AS lp
INNER JOIN lessons AS l
    ON lp.lesson_id = l.lesson_id
INNER JOIN modules AS m
    ON l.module_id = m.module_id
INNER JOIN courses AS c
    ON m.course_id = c.course_id
INNER JOIN enrollments AS e
    ON e.learner_id = lp.learner_id
   AND e.course_id = c.course_id
INNER JOIN users AS u
    ON lp.learner_id = u.user_id
WHERE e.enrollment_status = 'ACTIVE'
  AND lp.is_completed = FALSE
  AND NOT EXISTS (
      SELECT 1
      FROM certificates AS cert
      WHERE cert.enrollment_id = e.enrollment_id
  )
ORDER BY u.full_name ASC, l.lesson_order ASC;


-- ============================================================================
-- Question 9:
-- Business Question: Validate that database integrity constraints (PRIMARY KEY,
-- FOREIGN KEY, UNIQUE, NOT NULL, and CHECK) are actively enforced on the LMS
-- schema, and verify valid boundary values without leaving test artifacts.
-- Purpose: Demonstrates constraint inspection via INFORMATION_SCHEMA, boundary
--          validation inside a rolled-back transaction, and documented negative
--          constraint tests.
-- ============================================================================

-- 9a. Inspect all active constraints defined on lms_db tables
SELECT
    tc.table_name,
    tc.constraint_name,
    tc.constraint_type
FROM information_schema.table_constraints AS tc
WHERE tc.table_schema = 'lms_db'
ORDER BY tc.table_name, tc.constraint_type, tc.constraint_name;

-- 9b. Boundary-valid constraint verification (rolled back to keep seed clean)
START TRANSACTION;
INSERT INTO enrollments (learner_id, course_id, enrolled_at, amount_paid, enrollment_status)
VALUES (10, 5, '2026-12-16', 0.00, 'ACTIVE');

SELECT enrollment_id, learner_id, course_id, amount_paid, enrollment_status
FROM enrollments
WHERE learner_id = 10 AND course_id = 5;
ROLLBACK;

-- 9c. Negative constraint tests (run individually to observe MySQL rejections):
-- 1) UNIQUE constraint violation (duplicate email):
--    INSERT INTO users (role_id, full_name, email, password_hash)
--    VALUES (3, 'Duplicate Learner', 'arjun.mehta@student.lms.edu', 'hash_x');
--    Expected Error: ERROR 1062 (23000): Duplicate entry for key 'users.uq_users_email'
--
-- 2) CHECK constraint violation (negative course price):
--    INSERT INTO courses (instructor_id, course_code, title, category, price)
--    VALUES (2, 'BAD-101', 'Invalid Course', 'Testing', -500.00);
--    Expected Error: ERROR 3819 (HY000): Check constraint 'chk_courses_price' is violated.
--
-- 3) FOREIGN KEY constraint violation (non-existent role_id):
--    INSERT INTO users (role_id, full_name, email, password_hash)
--    VALUES (999, 'Invalid Role User', 'badrole@lms.edu', 'hash_x');
--    Expected Error: ERROR 1452 (23000): Cannot add or update a child row: a foreign key constraint fails
--
-- 4) NOT NULL constraint violation (NULL course title):
--    INSERT INTO courses (instructor_id, course_code, title, category)
--    VALUES (2, 'NULL-101', NULL, 'Testing');
--    Expected Error: ERROR 1048 (23000): Column 'title' cannot be null


-- ============================================================================
-- Question 10:
-- Business Question: Demonstrate atomic enrollment processing using ACID
-- transactions—first rolling back a cancelled enrollment attempt, then
-- committing a valid enrollment together with initial lesson progress.
-- Purpose: Demonstrates START TRANSACTION, ROLLBACK, and COMMIT to guarantee
--          atomicity and consistency across related tables.
-- ============================================================================

-- 10a. ROLLBACK demonstration: Enrollment is aborted before payment confirmation
START TRANSACTION;

INSERT INTO enrollments (learner_id, course_id, enrolled_at, amount_paid, enrollment_status)
VALUES (10, 4, '2026-12-16', 3499.00, 'ACTIVE');

-- Simulate payment gateway cancellation: undo uncommitted enrollment
ROLLBACK;

-- Verify Divya Patel (user_id = 10) has no enrollment in course_id = 4
SELECT enrollment_id, learner_id, course_id, enrollment_status
FROM enrollments
WHERE learner_id = 10;

-- 10b. COMMIT demonstration: Valid enrollment + initial lesson progress saved atomically
START TRANSACTION;

INSERT INTO enrollments (learner_id, course_id, enrolled_at, amount_paid, enrollment_status)
VALUES (10, 3, '2026-12-16', 1499.00, 'ACTIVE');

INSERT INTO lesson_progress (learner_id, lesson_id, is_completed, completion_percent, last_accessed_at, completed_at)
VALUES (10, 9, FALSE, 0, '2026-12-16 14:30:00', NULL);

COMMIT;

-- Verify both the enrollment and initial lesson progress persisted together
SELECT
    u.full_name AS learner_name,
    c.course_code,
    e.enrollment_status,
    e.amount_paid,
    l.title AS initial_lesson,
    lp.completion_percent
FROM enrollments AS e
INNER JOIN users AS u
    ON e.learner_id = u.user_id
INNER JOIN courses AS c
    ON e.course_id = c.course_id
INNER JOIN lesson_progress AS lp
    ON lp.learner_id = e.learner_id
INNER JOIN lessons AS l
    ON lp.lesson_id = l.lesson_id
WHERE e.learner_id = 10
  AND e.course_id = 3;
