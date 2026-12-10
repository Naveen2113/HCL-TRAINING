-- ============================================================
-- File: 06_group_by_having_aggregates.sql
-- Project: ASSIGNMENT-5-SQL-DATABASE
-- Description: Demonstrates COUNT(), AVG(), GROUP BY, and HAVING
--              to generate a course-wise enrollment and marks report.
-- ============================================================

USE student_course_db;

-- ------------------------------------------------------------
-- 1. Course-Wise Enrollment & Performance Report
-- Purpose: Display each course's name, total enrolled students,
--          and average marks, filtering to only courses with
--          at least 2 enrolled students using HAVING.
-- ------------------------------------------------------------
SELECT
    c.course_name,
    COUNT(e.student_id) AS total_enrolled_students,
    ROUND(AVG(e.marks), 2) AS average_marks
FROM courses c
INNER JOIN enrollments e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.student_id) >= 2
ORDER BY average_marks DESC;

-- ------------------------------------------------------------
-- 2. Reference Query (Without HAVING filter)
-- Purpose: Shows all courses including those with fewer than 2
--          students so you can compare the effect of HAVING.
-- ------------------------------------------------------------
SELECT
    c.course_name,
    COUNT(e.student_id) AS total_enrolled_students,
    ROUND(AVG(e.marks), 2) AS average_marks
FROM courses c
LEFT JOIN enrollments e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY total_enrolled_students DESC;
