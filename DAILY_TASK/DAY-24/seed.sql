-- ============================================================================
-- DAY-24 — ASSESSMENT 2: SQL CHECKPOINT
-- File: seed.sql
-- Purpose: Populates realistic sample data across all 13 LMS tables
-- Execution Order: Run after schema.sql
-- ============================================================================

USE lms_db;

-- ----------------------------------------------------------------------------
-- 1. ROLES (3 records)
-- ----------------------------------------------------------------------------
INSERT INTO roles (role_id, role_name, description) VALUES
(1, 'ADMIN',      'Platform administrator managing users, roles, and system policies'),
(2, 'INSTRUCTOR', 'Faculty member creating courses, assignments, and quizzes'),
(3, 'LEARNER',    'Enrolled student accessing lessons, submitting work, and earning certificates');

-- ----------------------------------------------------------------------------
-- 2. USERS (10 records: 1 Admin, 3 Instructors, 6 Learners)
-- ----------------------------------------------------------------------------
INSERT INTO users (user_id, role_id, full_name, email, password_hash, status) VALUES
(1,  1, 'Ananya Sharma',   'ananya.sharma@lms.edu',   'hash_admin_001', 'ACTIVE'),
(2,  2, 'Dr. Rajesh Nair', 'rajesh.nair@lms.edu',     'hash_inst_002',  'ACTIVE'),
(3,  2, 'Priya Menon',     'priya.menon@lms.edu',     'hash_inst_003',  'ACTIVE'),
(4,  2, 'Vikram Kulkarni', 'vikram.kulkarni@lms.edu', 'hash_inst_004',  'ACTIVE'),
(5,  3, 'Arjun Mehta',     'arjun.mehta@student.lms.edu',   'hash_lrn_005', 'ACTIVE'),
(6,  3, 'Sneha Iyer',      'sneha.iyer@student.lms.edu',    'hash_lrn_006', 'ACTIVE'),
(7,  3, 'Karthik Reddy',   'karthik.reddy@student.lms.edu', 'hash_lrn_007', 'ACTIVE'),
(8,  3, 'Meera Krishnan',  'meera.krishnan@student.lms.edu','hash_lrn_008', 'ACTIVE'),
(9,  3, 'Rohan Verma',     'rohan.verma@student.lms.edu',   'hash_lrn_009', 'ACTIVE'),
(10, 3, 'Divya Patel',     'divya.patel@student.lms.edu',   'hash_lrn_010', 'ACTIVE');

-- ----------------------------------------------------------------------------
-- 3. COURSES (5 records, including 1 course with zero enrollments)
-- ----------------------------------------------------------------------------
INSERT INTO courses (course_id, instructor_id, course_code, title, description, category, difficulty_level, price, is_published) VALUES
(1, 2, 'SQL-101',   'Relational Database & SQL Fundamentals', 'Database modeling, normalisation, joins, subqueries, and ACID transactions.', 'Data Engineering',     'BEGINNER',     1999.00, TRUE),
(2, 3, 'JAVA-201',  'Core Java & Object-Oriented Design',     'Object-oriented principles, collections, generics, and exception handling.',  'Software Development', 'INTERMEDIATE', 2499.00, TRUE),
(3, 2, 'PY-105',    'Python for Data Analytics',              'Python data structures, file processing, and exploratory data analysis.',     'Data Science',         'BEGINNER',     1499.00, TRUE),
(4, 4, 'CLOUD-301', 'Cloud Architecture & DevOps Essentials', 'Containerization, deployment pipelines, and cloud infrastructure patterns.',   'Cloud Computing',      'ADVANCED',     3499.00, TRUE),
(5, 4, 'SYS-401',   'Distributed Systems Design',             'Consensus protocols, replication, partitioning, and fault-tolerant systems.',  'Architecture',         'ADVANCED',     3999.00, FALSE);

-- ----------------------------------------------------------------------------
-- 4. MODULES (10 records: 2 per course)
-- ----------------------------------------------------------------------------
INSERT INTO modules (module_id, course_id, title, module_order, description) VALUES
(1,  1, 'Database Modeling & Normalisation',     1, 'ER modeling, keys, functional dependencies, 1NF to 3NF.'),
(2,  1, 'Joins, Aggregations & Transactions',    2, 'Multi-table joins, GROUP BY, subqueries, and ACID properties.'),
(3,  2, 'Classes, Interfaces & Inheritance',     1, 'Core OOP design concepts and SOLID design principles.'),
(4,  2, 'Collections & Exception Handling',      2, 'Lists, sets, maps, and defensive error handling.'),
(5,  3, 'Python Basics & Data Structures',       1, 'Control flow, lists, tuples, dictionaries, and functions.'),
(6,  3, 'Exploratory Data Processing',           2, 'Parsing CSV datasets and computing summary metrics.'),
(7,  4, 'Containers & Orchestration',            1, 'Building portable container images and multi-service stacks.'),
(8,  4, 'CI/CD Automation Pipelines',            2, 'Automated build, test, and release workflows.'),
(9,  5, 'Consistency & Replication Models',      1, 'CAP theorem, leader-follower replication, and quorum reads.'),
(10, 5, 'Fault Tolerance & Recovery',            2, 'Heartbeats, circuit breakers, and distributed consensus.');

-- ----------------------------------------------------------------------------
-- 5. LESSONS (14 records across modules)
-- ----------------------------------------------------------------------------
INSERT INTO lessons (lesson_id, module_id, title, content_type, duration_minutes, lesson_order) VALUES
(1,  1, 'ER Diagrams, Primary & Foreign Keys',   'VIDEO',   25, 1),
(2,  1, 'Normalisation from 1NF to 3NF',         'ARTICLE', 20, 2),
(3,  2, 'Mastering INNER and LEFT Joins',        'VIDEO',   35, 1),
(4,  2, 'ACID Properties & Transactions Lab',    'LAB',     45, 2),
(5,  3, 'Four Pillars of Object-Oriented Design','VIDEO',   30, 1),
(6,  3, 'Applying SOLID Principles',             'SLIDES',  20, 2),
(7,  4, 'Working with Lists, Sets & Maps',       'VIDEO',   40, 1),
(8,  4, 'Custom Exceptions Lab',                 'LAB',     30, 2),
(9,  5, 'Python Lists & Dictionaries',           'VIDEO',   25, 1),
(10, 5, 'File Handling Workshop',                'LAB',     30, 2),
(11, 6, 'Cleaning Tabular Datasets',             'ARTICLE', 25, 1),
(12, 7, 'Docker Image Layering',                 'VIDEO',   35, 1),
(13, 8, 'Zero-Downtime Deployment Lab',          'LAB',     40, 1),
(14, 9, 'Understanding the CAP Theorem',         'ARTICLE', 30, 1);

-- ----------------------------------------------------------------------------
-- 6. ENROLLMENTS (10 records; Course 5 has 0 enrollments; Learner 10 has 0)
-- ----------------------------------------------------------------------------
INSERT INTO enrollments (enrollment_id, learner_id, course_id, enrolled_at, amount_paid, enrollment_status) VALUES
(1,  5, 1, '2026-10-01', 1999.00, 'COMPLETED'),
(2,  6, 1, '2026-10-03', 1799.00, 'COMPLETED'),
(3,  7, 1, '2026-10-05', 1999.00, 'ACTIVE'),
(4,  8, 1, '2026-10-10', 1999.00, 'ACTIVE'),
(5,  5, 2, '2026-10-12', 2499.00, 'ACTIVE'),
(6,  7, 2, '2026-10-14', 2249.00, 'COMPLETED'),
(7,  9, 2, '2026-10-18', 2499.00, 'DROPPED'),
(8,  6, 3, '2026-11-01', 1499.00, 'ACTIVE'),
(9,  8, 3, '2026-11-02', 1499.00, 'ACTIVE'),
(10, 9, 4, '2026-11-05', 3499.00, 'ACTIVE');

-- ----------------------------------------------------------------------------
-- 7. ASSIGNMENTS (5 records across courses 1-4)
-- ----------------------------------------------------------------------------
INSERT INTO assignments (assignment_id, course_id, title, description, due_date, max_score) VALUES
(1, 1, 'Normalized Library Schema Design',  'Create a 3NF library schema with PK, FK, and CHECK constraints.', '2026-10-20', 100.00),
(2, 1, 'Complex Analytical Join Queries',   'Write multi-table join and aggregation queries for reports.',    '2026-11-05', 100.00),
(3, 2, 'Banking OOP Class Hierarchy',       'Model Savings and Checking accounts using polymorphism.',        '2026-11-10', 100.00),
(4, 3, 'Sales CSV Aggregation Script',      'Compute regional totals and averages from raw CSV files.',       '2026-11-20', 100.00),
(5, 4, 'Multi-Container Compose Blueprint', 'Author a production-ready container stack configuration.',       '2026-12-01', 100.00);

-- ----------------------------------------------------------------------------
-- 8. SUBMISSIONS (9 records with GRADED, SUBMITTED, LATE, and RESUBMIT)
-- ----------------------------------------------------------------------------
INSERT INTO submissions (submission_id, assignment_id, learner_id, submitted_at, submission_url, submission_status, score, feedback) VALUES
(1, 1, 5, '2026-10-18 14:20:00', 'https://lms.edu/subs/a1-arjun.sql',   'GRADED',    92.00, 'Clean 3NF design and well-named constraints.'),
(2, 1, 6, '2026-10-19 18:05:00', 'https://lms.edu/subs/a1-sneha.sql',   'GRADED',    88.50, 'Strong foreign key coverage; minor naming inconsistency.'),
(3, 1, 7, '2026-10-22 09:40:00', 'https://lms.edu/subs/a1-karthik.sql', 'LATE',      74.00, 'Submitted after due date; missing one CHECK constraint.'),
(4, 1, 8, '2026-10-20 21:15:00', 'https://lms.edu/subs/a1-meera.sql',   'SUBMITTED', NULL,  NULL),
(5, 2, 5, '2026-11-03 16:30:00', 'https://lms.edu/subs/a2-arjun.sql',   'GRADED',    95.00, 'Accurate LEFT JOIN and HAVING filters.'),
(6, 2, 6, '2026-11-04 11:10:00', 'https://lms.edu/subs/a2-sneha.sql',   'RESUBMIT',  62.00, 'GROUP BY misses non-aggregated column; please revise.'),
(7, 3, 5, '2026-11-09 20:00:00', 'https://lms.edu/subs/a3-arjun.zip',   'SUBMITTED', NULL,  NULL),
(8, 3, 7, '2026-11-08 15:45:00', 'https://lms.edu/subs/a3-karthik.zip', 'GRADED',    85.00, 'Good interface abstraction and unit coverage.'),
(9, 4, 6, '2026-11-18 17:10:00', 'https://lms.edu/subs/a4-sneha.py',    'GRADED',    91.00, 'Clear aggregation logic and edge-case handling.');

-- ----------------------------------------------------------------------------
-- 9. QUIZZES (4 records)
-- ----------------------------------------------------------------------------
INSERT INTO quizzes (quiz_id, course_id, title, total_marks, passing_marks, time_limit_minutes) VALUES
(1, 1, 'SQL & Normalisation Checkpoint', 50, 30, 30),
(2, 1, 'Transactions & Constraints Quiz', 40, 24, 25),
(3, 2, 'Java OOP Assessment',             50, 30, 35),
(4, 3, 'Python Basics Quiz',              30, 18, 20);

-- ----------------------------------------------------------------------------
-- 10. QUESTIONS (10 records across 4 quizzes)
-- ----------------------------------------------------------------------------
INSERT INTO questions (question_id, quiz_id, question_text, question_type, correct_answer, marks) VALUES
(1,  1, 'Which normal form removes transitive dependencies?', 'MCQ',          '3NF',                                      20),
(2,  1, 'A PRIMARY KEY column can contain NULL values.',      'TRUE_FALSE',   'FALSE',                                    15),
(3,  1, 'Which JOIN returns all rows from the left table?',   'SHORT_ANSWER', 'LEFT JOIN',                                15),
(4,  2, 'Which SQL statement undoes uncommitted changes?',    'MCQ',          'ROLLBACK',                                 20),
(5,  2, 'CHECK constraints validate values on INSERT/UPDATE.','TRUE_FALSE',   'TRUE',                                     20),
(6,  3, 'Which keyword prevents method overriding in Java?',  'MCQ',          'final',                                    25),
(7,  3, 'Which collection guarantees unique elements?',        'MCQ',          'Set',                                      25),
(8,  4, 'Which Python data structure stores key-value pairs?','MCQ',          'dict',                                     10),
(9,  4, 'Python tuples are immutable once created.',          'TRUE_FALSE',   'TRUE',                                     10),
(10, 4, 'Keyword used to define a function in Python.',       'SHORT_ANSWER', 'def',                                      10);

-- ----------------------------------------------------------------------------
-- 11. QUIZ_ATTEMPTS (10 records with varied scores and multiple attempts)
-- ----------------------------------------------------------------------------
INSERT INTO quiz_attempts (attempt_id, quiz_id, learner_id, attempt_number, attempted_at, score, passed) VALUES
(1,  1, 5, 1, '2026-10-15 10:00:00', 46.00, TRUE),
(2,  1, 6, 1, '2026-10-16 11:30:00', 42.00, TRUE),
(3,  1, 7, 1, '2026-10-17 09:15:00', 25.00, FALSE),
(4,  1, 7, 2, '2026-10-18 14:00:00', 36.00, TRUE),
(5,  1, 8, 1, '2026-10-19 16:45:00', 33.00, TRUE),
(6,  2, 5, 1, '2026-11-01 10:20:00', 38.00, TRUE),
(7,  2, 6, 1, '2026-11-02 15:10:00', 35.00, TRUE),
(8,  3, 7, 1, '2026-11-12 12:00:00', 44.00, TRUE),
(9,  3, 9, 1, '2026-11-13 18:30:00', 22.00, FALSE),
(10, 4, 6, 1, '2026-11-22 13:40:00', 28.00, TRUE);

-- ----------------------------------------------------------------------------
-- 12. LESSON_PROGRESS (12 records: both completed and incomplete lessons)
-- ----------------------------------------------------------------------------
INSERT INTO lesson_progress (progress_id, learner_id, lesson_id, is_completed, completion_percent, last_accessed_at, completed_at) VALUES
(1,  5, 1, TRUE,  100, '2026-10-02 09:30:00', '2026-10-02 09:30:00'),
(2,  5, 2, TRUE,  100, '2026-10-03 10:00:00', '2026-10-03 10:00:00'),
(3,  5, 3, TRUE,  100, '2026-10-10 11:15:00', '2026-10-10 11:15:00'),
(4,  5, 4, TRUE,  100, '2026-10-25 16:00:00', '2026-10-25 16:00:00'),
(5,  6, 1, TRUE,  100, '2026-10-04 14:00:00', '2026-10-04 14:00:00'),
(6,  6, 2, TRUE,  100, '2026-10-05 15:00:00', '2026-10-05 15:00:00'),
(7,  6, 3, TRUE,  100, '2026-10-12 17:20:00', '2026-10-12 17:20:00'),
(8,  6, 4, TRUE,  100, '2026-10-28 18:45:00', '2026-10-28 18:45:00'),
(9,  7, 1, TRUE,  100, '2026-10-06 10:30:00', '2026-10-06 10:30:00'),
(10, 7, 2, FALSE, 60,  '2026-10-08 11:00:00', NULL),
(11, 7, 3, FALSE, 25,  '2026-10-15 19:10:00', NULL),
(12, 8, 1, FALSE, 40,  '2026-10-14 20:05:00', NULL);

-- ----------------------------------------------------------------------------
-- 13. CERTIFICATES (3 records for completed enrollments 1, 2, and 6)
-- ----------------------------------------------------------------------------
INSERT INTO certificates (certificate_id, enrollment_id, certificate_code, issued_date, final_grade) VALUES
(1, 1, 'CERT-SQL101-2026-0001', '2026-11-12', 'A+'),
(2, 2, 'CERT-SQL101-2026-0002', '2026-11-15', 'A'),
(3, 6, 'CERT-JAVA201-2026-0003', '2026-11-28', 'B+');
