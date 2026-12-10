-- ============================================================================
-- File: 04_joins.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: INNER JOIN (students enrolled in multiple courses) and
--              LEFT JOIN (all students including those with no enrollments).
-- Target DBMS: MySQL 8.0
-- ============================================================================

USE online_course_enrollment;

-- Task 1: INNER JOIN
-- Retrieve students enrolled in multiple courses using INNER JOIN,
-- GROUP BY, and HAVING COUNT() > 1.
SELECT
    s.student_id      AS `Student ID`,
    s.student_name    AS `Student Name`,
    c.course_name     AS `Course Name`,
    e.enrollment_date AS `Enrollment Date`
FROM students s
INNER JOIN enrollments e ON s.student_id = e.student_id
INNER JOIN courses c     ON e.course_id = c.course_id
WHERE s.student_id IN (
    SELECT student_id
    FROM enrollments
    GROUP BY student_id
    HAVING COUNT(course_id) > 1
)
ORDER BY s.student_id, e.enrollment_date;

-- Task 2: LEFT JOIN
-- Display all students, including those who have not enrolled in any course.
SELECT
    s.student_id   AS `Student ID`,
    s.student_name AS `Student Name`,
    c.course_name  AS `Course Name`
FROM students s
LEFT JOIN enrollments e ON s.student_id = e.student_id
LEFT JOIN courses c     ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_name;
