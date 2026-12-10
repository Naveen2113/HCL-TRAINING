-- ============================================================
-- File: 02_create_tables.sql
-- Project: ASSIGNMENT-5-SQL-DATABASE
-- Description: Creates Students, Courses, and Enrollments tables
--              with Primary Keys, Foreign Keys, UNIQUE, and NOT NULL constraints.
-- ============================================================

USE student_course_db;

-- Drop tables in reverse dependency order if re-running from scratch
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;

-- ------------------------------------------------------------
-- Table 1: students
-- Stores personal and contact details of each student.
-- ------------------------------------------------------------
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name  VARCHAR(50) NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    age        INT NOT NULL,
    gender     VARCHAR(15) NOT NULL,
    city       VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Table 2: courses
-- Stores available training courses, duration, and fee.
-- ------------------------------------------------------------
CREATE TABLE courses (
    course_id       INT AUTO_INCREMENT PRIMARY KEY,
    course_name     VARCHAR(100) NOT NULL,
    course_duration VARCHAR(50) NOT NULL,
    course_fee      DECIMAL(10, 2) NOT NULL
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Table 3: enrollments
-- Junction table linking students and courses with enrollment
-- date and marks obtained.
-- ------------------------------------------------------------
CREATE TABLE enrollments (
    enrollment_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    course_id       INT NOT NULL,
    enrollment_date DATE NOT NULL,
    marks           INT,
    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_enrollments_course
        FOREIGN KEY (course_id) REFERENCES courses(course_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Verify created tables
SHOW TABLES;
