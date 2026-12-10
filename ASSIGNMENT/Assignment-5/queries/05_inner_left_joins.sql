-- ============================================================
-- File: 05_inner_left_joins.sql
-- Project: ASSIGNMENT-5-SQL-DATABASE
-- Description: Demonstrates INNER JOIN and LEFT JOIN across
--              students, enrollments, and courses tables.
-- ============================================================

USE student_course_db;

-- ------------------------------------------------------------
-- 1. INNER JOIN
-- Purpose: Display only students who are currently enrolled in
--          at least one course, along with course and marks details.
-- ------------------------------------------------------------
SELECT
    s.student_id,
    CONCAT(s.first_name, ' ', s.last_name) AS student_name,
    c.course_name,
    e.enrollment_date,
    e.marks
FROM students s
INNER JOIN enrollments e
    ON s.student_id = e.student_id
INNER JOIN courses c
    ON e.course_id = c.course_id
ORDER BY s.student_id, e.enrollment_date;

-- ------------------------------------------------------------
-- 2. LEFT JOIN
-- Purpose: Display ALL students, including those who are NOT
--          enrolled in any course (course_name, enrollment_date,
--          and marks will appear as NULL for unenrolled students).
-- ------------------------------------------------------------
SELECT
    s.student_id,
    CONCAT(s.first_name, ' ', s.last_name) AS student_name,
    s.city,
    c.course_name,
    e.enrollment_date,
    e.marks
FROM students s
LEFT JOIN enrollments e
    ON s.student_id = e.student_id
LEFT JOIN courses c
    ON e.course_id = c.course_id
ORDER BY s.student_id, e.enrollment_date;
