
-- =====================================================
-- DAY 20: PROJECT BUSINESS REPORTS
-- COLLEGE MANAGEMENT SYSTEM
-- =====================================================

CREATE DATABASE IF NOT EXISTS day20_college;
USE day20_college;

-- 1. CREATE TABLES

CREATE TABLE IF NOT EXISTS departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100),
    department_id INT,
    FOREIGN KEY (department_id)
        REFERENCES departments(department_id)
);

CREATE TABLE IF NOT EXISTS faculty (
    faculty_id INT PRIMARY KEY,
    faculty_name VARCHAR(100),
    department_id INT,
    FOREIGN KEY (department_id)
        REFERENCES departments(department_id)
);

CREATE TABLE IF NOT EXISTS classrooms (
    classroom_id INT PRIMARY KEY,
    classroom_name VARCHAR(100),
    capacity INT
);

CREATE TABLE IF NOT EXISTS courses (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100),
    department_id INT,
    classroom_id INT,
    FOREIGN KEY (department_id)
        REFERENCES departments(department_id),
    FOREIGN KEY (classroom_id)
        REFERENCES classrooms(classroom_id)
);

CREATE TABLE IF NOT EXISTS registrations (
    registration_id INT PRIMARY KEY,
    student_id INT,
    course_id INT,
    FOREIGN KEY (student_id)
        REFERENCES students(student_id),
    FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
);


-- 2. INSERT SAMPLE DATA

INSERT INTO departments VALUES
(1, 'Computer Science'),
(2, 'Information Technology'),
(3, 'Electronics');

INSERT INTO students VALUES
(101, 'Arun', 1),
(102, 'Bala', 1),
(103, 'Charan', 2),
(104, 'Divya', 2),
(105, 'Elango', 3),
(106, 'Farhan', 1);

INSERT INTO faculty VALUES
(1, 'Ramesh', 1),
(2, 'Suresh', 2),
(3, 'Priya', 3);

INSERT INTO classrooms VALUES
(1, 'Room A', 60),
(2, 'Room B', 40),
(3, 'Room C', 50);

INSERT INTO courses VALUES
(201, 'Java Programming', 1, 1),
(202, 'Python Programming', 1, 1),
(203, 'Database Systems', 1, 2),
(204, 'Web Development', 1, 2),
(205, 'Networking', 2, 3),
(206, 'Digital Electronics', 3, 3);

INSERT INTO registrations VALUES
(1, 101, 201),
(2, 102, 201),
(3, 103, 205),
(4, 104, 205),
(5, 105, 206),
(6, 101, 202),
(7, 102, 203),
(8, 103, 204),
(9, 104, 202);


-- =====================================================
-- 3. FIVE BUSINESS REPORTS
-- =====================================================

-- REPORT 1:
-- Total students registered for each course.

SELECT
    c.course_id,
    c.course_name,
    COUNT(r.registration_id) AS total_students
FROM courses c
LEFT JOIN registrations r
    ON c.course_id = r.course_id
GROUP BY c.course_id, c.course_name
ORDER BY total_students DESC;


-- REPORT 2:
-- Students who have not registered for any course.

SELECT
    s.student_id,
    s.student_name
FROM students s
LEFT JOIN registrations r
    ON s.student_id = r.student_id
WHERE r.registration_id IS NULL;


-- REPORT 3:
-- Display faculty and their departments.

SELECT
    f.faculty_id,
    f.faculty_name,
    d.department_name
FROM faculty f
INNER JOIN departments d
    ON f.department_id = d.department_id
ORDER BY d.department_name;


-- REPORT 4:
-- Departments offering more than two courses.

SELECT
    d.department_id,
    d.department_name,
    COUNT(c.course_id) AS total_courses
FROM departments d
INNER JOIN courses c
    ON d.department_id = c.department_id
GROUP BY d.department_id, d.department_name
HAVING COUNT(c.course_id) > 2;


-- REPORT 5:
-- Classroom utilization based on student registrations.

SELECT
    cr.classroom_id,
    cr.classroom_name,
    cr.capacity,
    COUNT(DISTINCT r.student_id) AS registered_students
FROM classrooms cr
LEFT JOIN courses c
    ON cr.classroom_id = c.classroom_id
LEFT JOIN registrations r
    ON c.course_id = r.course_id
GROUP BY
    cr.classroom_id,
    cr.classroom_name,
    cr.capacity
ORDER BY registered_students DESC;
