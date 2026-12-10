-- ============================================================
-- File: 03_insert_records.sql
-- Project: ASSIGNMENT-5-SQL-DATABASE
-- Description: Inserts sample records into students (12),
--              courses (5), and enrollments (16).
-- ============================================================

USE student_course_db;

-- ------------------------------------------------------------
-- 1. Insert 12 Student Records
-- Note: Students 11 and 12 are intentionally not enrolled in any
-- course so that LEFT JOIN queries can demonstrate unenrolled students.
-- ------------------------------------------------------------
INSERT INTO students (first_name, last_name, email, age, gender, city) VALUES
('Aarav',   'Sharma',    'aarav.sharma@gmail.com',    21, 'Male',   'Bengaluru'),
('Ananya',  'Reddy',     'ananya.reddy@gmail.com',    22, 'Female', 'Hyderabad'),
('Rohan',   'Patel',     'rohan.patel@yahoo.com',     23, 'Male',   'Pune'),
('Priya',   'Nair',      'priya.nair@gmail.com',      20, 'Female', 'Chennai'),
('Vikram',  'Singh',     'vikram.singh@outlook.com',  24, 'Male',   'Delhi'),
('Sneha',   'Kulkarni',  'sneha.kulkarni@gmail.com',  21, 'Female', 'Pune'),
('Karthik', 'Rao',       'karthik.rao@gmail.com',     22, 'Male',   'Bengaluru'),
('Meera',   'Iyer',      'meera.iyer@yahoo.com',      19, 'Female', 'Chennai'),
('Arjun',   'Mehta',     'arjun.mehta@gmail.com',     25, 'Male',   'Mumbai'),
('Divya',   'Menon',     'divya.menon@gmail.com',     22, 'Female', 'Hyderabad'),
('Siddharth','Joshi',    'siddharth.joshi@gmail.com', 20, 'Male',   'Mumbai'),
('Neha',    'Kapoor',    'neha.kapoor@outlook.com',   23, 'Female', 'Delhi');

-- ------------------------------------------------------------
-- 2. Insert 5 Course Records
-- ------------------------------------------------------------
INSERT INTO courses (course_name, course_duration, course_fee) VALUES
('SQL and Relational Databases',  '8 Weeks',  12000.00),
('Java Full Stack Development',   '16 Weeks', 28000.00),
('Python for Data Science',       '12 Weeks', 22000.00),
('Web Development with React',    '10 Weeks', 18000.00),
('Cloud Computing Fundamentals',  '6 Weeks',  15000.00);

-- ------------------------------------------------------------
-- 3. Insert 16 Enrollment Records
-- Note: Course 5 has only 1 enrollment so HAVING COUNT >= 2
--       filters it out in the course-wise report.
-- ------------------------------------------------------------
INSERT INTO enrollments (student_id, course_id, enrollment_date, marks) VALUES
(1,  1, '2026-01-10', 88),
(1,  2, '2026-01-15', 84),
(2,  1, '2026-01-12', 92),
(2,  3, '2026-01-20', 89),
(3,  2, '2026-01-18', 76),
(4,  1, '2026-01-22', 95),
(4,  4, '2026-02-01', 91),
(5,  3, '2026-01-25', 79),
(6,  1, '2026-02-03', 85),
(6,  4, '2026-02-05', 82),
(7,  2, '2026-02-07', 74),
(7,  3, '2026-02-10', 81),
(8,  4, '2026-02-12', 90),
(9,  2, '2026-02-14', 68),
(10, 3, '2026-02-16', 87),
(10, 5, '2026-02-18', 93);

-- Quick verification of row counts
SELECT 'students' AS table_name, COUNT(*) AS total_rows FROM students
UNION ALL
SELECT 'courses', COUNT(*) FROM courses
UNION ALL
SELECT 'enrollments', COUNT(*) FROM enrollments;
