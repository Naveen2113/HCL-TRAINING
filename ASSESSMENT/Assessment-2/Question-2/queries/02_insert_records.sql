-- ============================================================================
-- File: 02_insert_records.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: Inserts realistic sample data into students (10), courses (5),
--              enrollments (15), and payments (15).
-- Target DBMS: MySQL 8.0
-- ============================================================================

USE online_course_enrollment;

-- 1. Insert 10 Students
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

-- 2. Insert 5 Courses (fees between 5,000 and 20,000)
INSERT INTO courses (course_id, course_name, category, course_fee) VALUES
(201, 'Java Programming',           'Programming',  12000.00),
(202, 'Python Programming',         'Programming',  10000.00),
(203, 'Database Management System', 'Database',     15000.00),
(204, 'Web Development',            'Full Stack',   18000.00),
(205, 'Data Analytics',             'Data Science', 20000.00);

-- 3. Insert 15 Enrollments
--    Students 101-105 have multiple enrollments; 106-108 have 1 enrollment;
--    Students 109-110 have no enrollments; Course 205 has 0 enrollments.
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

-- 4. Insert 15 Corresponding Payment Records (Successful, Pending, Failed)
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
