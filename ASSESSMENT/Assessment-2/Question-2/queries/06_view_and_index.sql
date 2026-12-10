-- ============================================================================
-- File: 06_view_and_index.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: Creates student_course_payment_view and idx_enrollment_student_id,
--              then verifies both with SELECT and EXPLAIN.
-- Target DBMS: MySQL 8.0
-- ============================================================================

USE online_course_enrollment;

-- PART 8: Create VIEW joining all four tables
CREATE OR REPLACE VIEW student_course_payment_view AS
SELECT
    s.student_name,
    c.course_name,
    e.enrollment_date,
    p.payment_status
FROM students s
INNER JOIN enrollments e ON s.student_id = e.student_id
INNER JOIN courses c     ON e.course_id = c.course_id
INNER JOIN payments p    ON e.enrollment_id = p.enrollment_id;

-- Verify the VIEW
SELECT *
FROM student_course_payment_view
ORDER BY enrollment_date, student_name;

-- PART 9: Create INDEX on enrollments(student_id)
CREATE INDEX idx_enrollment_student_id
ON enrollments(student_id);

-- Demonstrate index usage with SELECT and EXPLAIN
EXPLAIN
SELECT
    enrollment_id,
    student_id,
    course_id,
    enrollment_date,
    status
FROM enrollments
WHERE student_id = 101;

SELECT
    enrollment_id,
    student_id,
    course_id,
    enrollment_date,
    status
FROM enrollments
WHERE student_id = 101;
