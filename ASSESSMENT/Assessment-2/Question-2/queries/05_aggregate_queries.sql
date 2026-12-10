-- ============================================================================
-- File: 05_aggregate_queries.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: Aggregate reports using GROUP BY, COUNT, HAVING, and SUM.
-- Target DBMS: MySQL 8.0
-- ============================================================================

USE online_course_enrollment;

-- Task 1: Course-wise Enrollment Report (includes courses with zero enrollments)
SELECT
    c.course_id              AS `Course ID`,
    c.course_name            AS `Course Name`,
    COUNT(e.enrollment_id)   AS `Total Enrollments`
FROM courses c
LEFT JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY `Total Enrollments` DESC, c.course_id;

-- Task 2: Courses having more than three enrollments using HAVING COUNT(*) > 3
SELECT
    c.course_id   AS `Course ID`,
    c.course_name AS `Course Name`,
    COUNT(*)      AS `Total Enrollments`
FROM courses c
INNER JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(*) > 3
ORDER BY `Total Enrollments` DESC, c.course_id;

-- Task 3: Total Revenue collected from successful payments only
SELECT
    SUM(amount) AS total_successful_revenue
FROM payments
WHERE payment_status = 'Successful';
