-- ============================================================================
-- File: 03_basic_queries.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: Basic SELECT, WHERE, and BETWEEN queries.
-- Target DBMS: MySQL 8.0
-- ============================================================================

USE online_course_enrollment;

-- 1. Display all students
SELECT
    student_id,
    student_name,
    department,
    email,
    admission_date
FROM students
ORDER BY student_id;

-- 2. Display all courses
SELECT
    course_id,
    course_name,
    category,
    course_fee
FROM courses
ORDER BY course_id;

-- 3. Retrieve students belonging to the Computer Science department using WHERE
SELECT
    student_id,
    student_name,
    department,
    email,
    admission_date
FROM students
WHERE department = 'Computer Science'
ORDER BY student_id;

-- 4. Display courses with fees between 5,000 and 20,000 using BETWEEN
SELECT
    course_id,
    course_name,
    category,
    course_fee
FROM courses
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee;
