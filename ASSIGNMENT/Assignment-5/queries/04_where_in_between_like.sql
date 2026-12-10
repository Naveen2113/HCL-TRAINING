-- ============================================================
-- File: 04_where_in_between_like.sql
-- Project: ASSIGNMENT-5-SQL-DATABASE
-- Description: Demonstrates SELECT queries using WHERE, IN,
--              BETWEEN, and LIKE operators.
-- ============================================================

USE student_course_db;

-- ------------------------------------------------------------
-- 1. SELECT with WHERE
-- Purpose: Find all students who live in Bengaluru.
-- ------------------------------------------------------------
SELECT
    student_id,
    first_name,
    last_name,
    email,
    city
FROM students
WHERE city = 'Bengaluru';

-- ------------------------------------------------------------
-- 2. SELECT with IN
-- Purpose: Find all students located in Bengaluru, Hyderabad, or Pune.
-- ------------------------------------------------------------
SELECT
    student_id,
    first_name,
    last_name,
    city
FROM students
WHERE city IN ('Bengaluru', 'Hyderabad', 'Pune')
ORDER BY city, first_name;

-- ------------------------------------------------------------
-- 3. SELECT with BETWEEN
-- Purpose: Find all enrollments where marks are between 80 and 90 (inclusive).
-- ------------------------------------------------------------
SELECT
    enrollment_id,
    student_id,
    course_id,
    enrollment_date,
    marks
FROM enrollments
WHERE marks BETWEEN 80 AND 90
ORDER BY marks DESC;

-- ------------------------------------------------------------
-- 4. SELECT with LIKE
-- Purpose: Find all students whose first name starts with 'A'
--          or who use a Gmail address.
-- ------------------------------------------------------------
-- Example A: First name starting with 'A'
SELECT
    student_id,
    first_name,
    last_name,
    email
FROM students
WHERE first_name LIKE 'A%';

-- Example B: Students with a '@gmail.com' email address
SELECT
    student_id,
    first_name,
    last_name,
    email
FROM students
WHERE email LIKE '%@gmail.com';
