-- ============================================================================
-- File: 01_create_tables.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: Creates the database and the four core InnoDB tables with
--              PRIMARY KEY, FOREIGN KEY, UNIQUE, and CHECK constraints.
-- Target DBMS: MySQL 8.0
-- ============================================================================

CREATE DATABASE IF NOT EXISTS online_course_enrollment;
USE online_course_enrollment;

-- Drop tables in reverse dependency order for clean re-execution
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;

-- 1. Students Table
CREATE TABLE students (
    student_id     INT          PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    department     VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE         NOT NULL
) ENGINE=InnoDB;

-- 2. Courses Table
CREATE TABLE courses (
    course_id   INT            PRIMARY KEY,
    course_name VARCHAR(100)   NOT NULL,
    category    VARCHAR(50)    NOT NULL,
    course_fee  DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_course_fee_positive CHECK (course_fee > 0)
) ENGINE=InnoDB;

-- 3. Enrollments Table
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

-- 4. Payments Table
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
