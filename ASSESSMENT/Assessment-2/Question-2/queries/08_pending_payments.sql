-- ============================================================================
-- File: 08_pending_payments.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: Identifies enrolled students who have not completed payment
--              (Pending, Failed, or missing payment record via LEFT JOIN).
-- Target DBMS: MySQL 8.0
-- ============================================================================

USE online_course_enrollment;

SELECT
    s.student_id                              AS `Student ID`,
    s.student_name                            AS `Student Name`,
    c.course_name                             AS `Course Name`,
    e.enrollment_id                           AS `Enrollment ID`,
    COALESCE(p.payment_status, 'No Payment')  AS `Payment Status`
FROM enrollments e
INNER JOIN students s ON e.student_id = s.student_id
INNER JOIN courses c  ON e.course_id = c.course_id
LEFT JOIN payments p  ON e.enrollment_id = p.enrollment_id
WHERE p.payment_status IN ('Pending', 'Failed')
   OR p.payment_id IS NULL
ORDER BY s.student_id, e.enrollment_id;
