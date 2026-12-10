-- ============================================================================
-- File: database/online_course_enrollment.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: Complete end-to-end executable MySQL 8.0 script containing
--              database creation, schema DDL, sample data, queries, view,
--              index, transactions, and pending payment reporting.
-- Target DBMS: MySQL 8.0 / MySQL Workbench
-- ============================================================================

-- ============================================================================
-- 1. DATABASE CREATION
-- ============================================================================
CREATE DATABASE IF NOT EXISTS online_course_enrollment;
USE online_course_enrollment;

-- ============================================================================
-- 2. TABLE CREATION
-- ============================================================================
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;

-- Students Table
CREATE TABLE students (
    student_id     INT          PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    department     VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE         NOT NULL
) ENGINE=InnoDB;

-- Courses Table
CREATE TABLE courses (
    course_id   INT            PRIMARY KEY,
    course_name VARCHAR(100)   NOT NULL,
    category    VARCHAR(50)    NOT NULL,
    course_fee  DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_course_fee_positive CHECK (course_fee > 0)
) ENGINE=InnoDB;

-- Enrollments Table
CREATE TABLE enrollments (
    enrollment_id   INT         PRIMARY KEY,
    student_id      INT         NOT NULL,
    course_id       INT         NOT NULL,
    enrollment_date DATE        NOT NULL,
    status          VARCHAR(20) NOT NULL,
    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_enrollments_course
        FOREIGN KEY (course_id) REFERENCES courses(course_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_enrollment_status
        CHECK (status IN ('Pending', 'Active', 'Completed')),
    CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id)
) ENGINE=InnoDB;

-- Payments Table
CREATE TABLE payments (
    payment_id     INT            PRIMARY KEY,
    enrollment_id  INT            NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL,
    payment_date   DATE           NULL,
    payment_status VARCHAR(20)    NOT NULL,
    CONSTRAINT fk_payments_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_payment_amount_non_negative
        CHECK (amount >= 0),
    CONSTRAINT chk_payment_status
        CHECK (payment_status IN ('Pending', 'Successful', 'Failed'))
) ENGINE=InnoDB;

-- ============================================================================
-- 3. SAMPLE DATA INSERTION
-- ============================================================================

-- 10 Students
INSERT INTO students (student_id, student_name, department, email, admission_date) VALUES
(101, 'Aarav Sharma',    'Computer Science',       'aarav.sharma@example.in',    '2024-07-15'),
(102, 'Priya Nair',      'Information Technology', 'priya.nair@example.in',      '2024-07-16'),
(103, 'Rohan Verma',     'Computer Science',       'rohan.verma@example.in',     '2024-07-18'),
(104, 'Ananya Iyer',     'Electronics',            'ananya.iyer@example.in',     '2024-07-20'),
(105, 'Vikram Patel',    'Mechanical',             'vikram.patel@example.in',    '2024-07-22'),
(106, 'Sneha Kulkarni',  'Computer Science',       'sneha.kulkarni@example.in',  '2024-07-25'),
(107, 'Karthik Reddy',   'Information Technology', 'karthik.reddy@example.in',   '2024-07-28'),
(108, 'Meera Joshi',     'Civil',                  'meera.joshi@example.in',     '2024-08-01'),
(109, 'Arjun Deshmukh',  'Electronics',            'arjun.deshmukh@example.in',  '2024-08-03'),
(110, 'Divya Menon',     'Mechanical',             'divya.menon@example.in',     '2024-08-05');

-- 5 Courses
INSERT INTO courses (course_id, course_name, category, course_fee) VALUES
(201, 'Java Programming',           'Programming',  12000.00),
(202, 'Python Programming',         'Programming',  10000.00),
(203, 'Database Management System', 'Database',     15000.00),
(204, 'Web Development',            'Full Stack',   18000.00),
(205, 'Data Analytics',             'Data Science', 20000.00);

-- 15 Enrollments
INSERT INTO enrollments (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
(301, 101, 201, '2024-08-10', 'Completed'),
(302, 101, 202, '2024-08-15', 'Active'),
(303, 101, 203, '2024-09-01', 'Pending'),
(304, 102, 201, '2024-08-12', 'Completed'),
(305, 102, 204, '2024-09-05', 'Active'),
(306, 103, 201, '2024-08-14', 'Active'),
(307, 103, 202, '2024-08-20', 'Pending'),
(308, 103, 203, '2024-09-08', 'Active'),
(309, 104, 202, '2024-08-18', 'Completed'),
(310, 104, 203, '2024-09-10', 'Pending'),
(311, 105, 201, '2024-08-22', 'Active'),
(312, 105, 204, '2024-09-12', 'Pending'),
(313, 106, 201, '2024-08-25', 'Completed'),
(314, 107, 202, '2024-09-15', 'Pending'),
(315, 108, 203, '2024-09-18', 'Active');

-- 15 Payments
INSERT INTO payments (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
(401, 301, 12000.00, '2024-08-10', 'Successful'),
(402, 302, 10000.00, '2024-08-15', 'Successful'),
(403, 303, 15000.00, NULL,         'Pending'),
(404, 304, 12000.00, '2024-08-12', 'Successful'),
(405, 305, 18000.00, '2024-09-05', 'Successful'),
(406, 306, 12000.00, '2024-08-14', 'Successful'),
(407, 307, 10000.00, '2024-08-20', 'Failed'),
(408, 308, 15000.00, '2024-09-08', 'Successful'),
(409, 309, 10000.00, '2024-08-18', 'Successful'),
(410, 310, 15000.00, NULL,         'Pending'),
(411, 311, 12000.00, '2024-08-22', 'Successful'),
(412, 312, 18000.00, '2024-09-12', 'Failed'),
(413, 313, 12000.00, '2024-08-25', 'Successful'),
(414, 314, 10000.00, NULL,         'Pending'),
(415, 315, 15000.00, '2024-09-18', 'Successful');

-- ============================================================================
-- 4. BASIC QUERIES
-- ============================================================================

-- 4.1 Display all students
SELECT
    student_id,
    student_name,
    department,
    email,
    admission_date
FROM students
ORDER BY student_id;

-- 4.2 Display all courses
SELECT
    course_id,
    course_name,
    category,
    course_fee
FROM courses
ORDER BY course_id;

-- 4.3 Students in Computer Science department
SELECT
    student_id,
    student_name,
    department,
    email,
    admission_date
FROM students
WHERE department = 'Computer Science'
ORDER BY student_id;

-- 4.4 Courses with fees between 5,000 and 20,000
SELECT
    course_id,
    course_name,
    category,
    course_fee
FROM courses
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee;

-- ============================================================================
-- 5. JOIN QUERIES
-- ============================================================================

-- 5.1 INNER JOIN: Students enrolled in multiple courses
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

-- 5.2 LEFT JOIN: All students including those with no enrollments
SELECT
    s.student_id   AS `Student ID`,
    s.student_name AS `Student Name`,
    c.course_name  AS `Course Name`
FROM students s
LEFT JOIN enrollments e ON s.student_id = e.student_id
LEFT JOIN courses c     ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_name;

-- ============================================================================
-- 6. AGGREGATE QUERIES
-- ============================================================================

-- 6.1 Course-wise Enrollment Report (including courses with 0 enrollments)
SELECT
    c.course_id            AS `Course ID`,
    c.course_name          AS `Course Name`,
    COUNT(e.enrollment_id) AS `Total Enrollments`
FROM courses c
LEFT JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY `Total Enrollments` DESC, c.course_id;

-- 6.2 Courses with more than 3 enrollments
SELECT
    c.course_id   AS `Course ID`,
    c.course_name AS `Course Name`,
    COUNT(*)      AS `Total Enrollments`
FROM courses c
INNER JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(*) > 3
ORDER BY `Total Enrollments` DESC, c.course_id;

-- 6.3 Total Revenue from Successful Payments
SELECT
    SUM(amount) AS total_successful_revenue
FROM payments
WHERE payment_status = 'Successful';

-- ============================================================================
-- 7. VIEW CREATION
-- ============================================================================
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

SELECT *
FROM student_course_payment_view
ORDER BY enrollment_date, student_name;

-- ============================================================================
-- 8. INDEX CREATION
-- ============================================================================
CREATE INDEX idx_enrollment_student_id
ON enrollments(student_id);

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

-- ============================================================================
-- 9. TRANSACTION EXAMPLES (COMMIT & ROLLBACK)
-- ============================================================================

-- 9.1 COMMIT Example
START TRANSACTION;

UPDATE payments
SET payment_status = 'Successful',
    payment_date   = '2024-09-20'
WHERE payment_id = 403;

SELECT
    payment_id,
    enrollment_id,
    amount,
    payment_date,
    payment_status
FROM payments
WHERE payment_id = 403;

COMMIT;

SELECT
    payment_id,
    enrollment_id,
    amount,
    payment_date,
    payment_status
FROM payments
WHERE payment_id = 403;

-- 9.2 ROLLBACK Example
START TRANSACTION;

UPDATE payments
SET amount = 12500.00
WHERE payment_id = 410;

SELECT
    payment_id,
    enrollment_id,
    amount,
    payment_date,
    payment_status
FROM payments
WHERE payment_id = 410;

ROLLBACK;

SELECT
    payment_id,
    enrollment_id,
    amount,
    payment_date,
    payment_status
FROM payments
WHERE payment_id = 410;

-- ============================================================================
-- 10. PENDING PAYMENT QUERY
-- ============================================================================
-- Note: payment_id = 403 was committed as 'Successful' in Section 9.1,
-- so this query reports the remaining Pending, Failed, or missing payments.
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
