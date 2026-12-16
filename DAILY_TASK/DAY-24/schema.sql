-- ============================================================================
-- DAY-24 — ASSESSMENT 2: SQL CHECKPOINT
-- File: schema.sql
-- Purpose: Complete relational database schema for Learning Management System
-- Target RDBMS: MySQL 8.0+ (InnoDB, utf8mb4)
-- Normalisation: Designed up to 3NF (eliminates repeating groups, partial
--                dependencies, and transitive dependencies)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS lms_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE lms_db;

-- Drop tables in reverse dependency order for clean re-execution
DROP TABLE IF EXISTS certificates;
DROP TABLE IF EXISTS lesson_progress;
DROP TABLE IF EXISTS quiz_attempts;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS quizzes;
DROP TABLE IF EXISTS submissions;
DROP TABLE IF EXISTS assignments;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS lessons;
DROP TABLE IF EXISTS modules;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;

-- ----------------------------------------------------------------------------
-- 1. ROLES: Stores distinct platform roles (e.g., ADMIN, INSTRUCTOR, LEARNER)
-- ----------------------------------------------------------------------------
CREATE TABLE roles (
    role_id     INT AUTO_INCREMENT PRIMARY KEY,
    role_name   VARCHAR(50)  NOT NULL,
    description VARCHAR(255) NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_roles_role_name UNIQUE (role_name)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. USERS: Stores platform users linked to a single role
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    role_id       INT          NOT NULL,
    full_name     VARCHAR(120) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id) REFERENCES roles (role_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_users_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. COURSES: Stores courses created and taught by instructors
-- ----------------------------------------------------------------------------
CREATE TABLE courses (
    course_id        INT AUTO_INCREMENT PRIMARY KEY,
    instructor_id    INT            NOT NULL,
    course_code      VARCHAR(20)    NOT NULL,
    title            VARCHAR(150)   NOT NULL,
    description      TEXT           NULL,
    category         VARCHAR(80)    NOT NULL,
    difficulty_level VARCHAR(20)    NOT NULL DEFAULT 'BEGINNER',
    price            DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    is_published     BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_courses_code UNIQUE (course_code),
    CONSTRAINT fk_courses_instructor
        FOREIGN KEY (instructor_id) REFERENCES users (user_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_courses_difficulty
        CHECK (difficulty_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
    CONSTRAINT chk_courses_price
        CHECK (price >= 0.00)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. MODULES: Ordered instructional sections belonging to a course
-- ----------------------------------------------------------------------------
CREATE TABLE modules (
    module_id    INT AUTO_INCREMENT PRIMARY KEY,
    course_id    INT          NOT NULL,
    title        VARCHAR(150) NOT NULL,
    module_order INT          NOT NULL,
    description  TEXT         NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_modules_course_order UNIQUE (course_id, module_order),
    CONSTRAINT fk_modules_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_modules_order
        CHECK (module_order > 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. LESSONS: Ordered learning units inside a module
-- ----------------------------------------------------------------------------
CREATE TABLE lessons (
    lesson_id        INT AUTO_INCREMENT PRIMARY KEY,
    module_id        INT          NOT NULL,
    title            VARCHAR(150) NOT NULL,
    content_type     VARCHAR(20)  NOT NULL DEFAULT 'VIDEO',
    duration_minutes INT          NOT NULL,
    lesson_order     INT          NOT NULL,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_lessons_module_order UNIQUE (module_id, lesson_order),
    CONSTRAINT fk_lessons_module
        FOREIGN KEY (module_id) REFERENCES modules (module_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_lessons_content_type
        CHECK (content_type IN ('VIDEO', 'ARTICLE', 'LAB', 'SLIDES')),
    CONSTRAINT chk_lessons_duration
        CHECK (duration_minutes > 0),
    CONSTRAINT chk_lessons_order
        CHECK (lesson_order > 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. ENROLLMENTS: Links learners to courses with fee and status tracking
-- ----------------------------------------------------------------------------
CREATE TABLE enrollments (
    enrollment_id     INT AUTO_INCREMENT PRIMARY KEY,
    learner_id        INT            NOT NULL,
    course_id         INT            NOT NULL,
    enrolled_at       DATE           NOT NULL,
    amount_paid       DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    enrollment_status VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uq_enrollments_learner_course UNIQUE (learner_id, course_id),
    CONSTRAINT fk_enrollments_learner
        FOREIGN KEY (learner_id) REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_enrollments_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_enrollments_amount_paid
        CHECK (amount_paid >= 0.00),
    CONSTRAINT chk_enrollments_status
        CHECK (enrollment_status IN ('ACTIVE', 'COMPLETED', 'DROPPED'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. ASSIGNMENTS: Practical coursework associated with a course
-- ----------------------------------------------------------------------------
CREATE TABLE assignments (
    assignment_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id     INT           NOT NULL,
    title         VARCHAR(150)  NOT NULL,
    description   TEXT          NULL,
    due_date      DATE          NOT NULL,
    max_score     DECIMAL(5, 2) NOT NULL DEFAULT 100.00,
    created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assignments_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_assignments_max_score
        CHECK (max_score > 0.00)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 8. SUBMISSIONS: Learner assignment submissions and grading details
-- ----------------------------------------------------------------------------
CREATE TABLE submissions (
    submission_id     INT AUTO_INCREMENT PRIMARY KEY,
    assignment_id     INT           NOT NULL,
    learner_id        INT           NOT NULL,
    submitted_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submission_url    VARCHAR(255)  NOT NULL,
    submission_status VARCHAR(20)   NOT NULL DEFAULT 'SUBMITTED',
    score             DECIMAL(5, 2) NULL,
    feedback          TEXT          NULL,
    CONSTRAINT uq_submissions_assignment_learner UNIQUE (assignment_id, learner_id),
    CONSTRAINT fk_submissions_assignment
        FOREIGN KEY (assignment_id) REFERENCES assignments (assignment_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_submissions_learner
        FOREIGN KEY (learner_id) REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_submissions_status
        CHECK (submission_status IN ('SUBMITTED', 'GRADED', 'LATE', 'RESUBMIT')),
    CONSTRAINT chk_submissions_score
        CHECK (score IS NULL OR (score >= 0.00 AND score <= 100.00))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 9. QUIZZES: Knowledge checkpoints attached to a course
-- ----------------------------------------------------------------------------
CREATE TABLE quizzes (
    quiz_id            INT AUTO_INCREMENT PRIMARY KEY,
    course_id          INT          NOT NULL,
    title              VARCHAR(150) NOT NULL,
    total_marks        INT          NOT NULL,
    passing_marks      INT          NOT NULL,
    time_limit_minutes INT          NOT NULL DEFAULT 30,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_quizzes_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_quizzes_total_marks
        CHECK (total_marks > 0),
    CONSTRAINT chk_quizzes_passing_marks
        CHECK (passing_marks >= 0 AND passing_marks <= total_marks),
    CONSTRAINT chk_quizzes_time_limit
        CHECK (time_limit_minutes > 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 10. QUESTIONS: Individual questions belonging to a quiz
-- ----------------------------------------------------------------------------
CREATE TABLE questions (
    question_id    INT AUTO_INCREMENT PRIMARY KEY,
    quiz_id        INT          NOT NULL,
    question_text  TEXT         NOT NULL,
    question_type  VARCHAR(20)  NOT NULL DEFAULT 'MCQ',
    correct_answer VARCHAR(255) NOT NULL,
    marks          INT          NOT NULL DEFAULT 5,
    CONSTRAINT fk_questions_quiz
        FOREIGN KEY (quiz_id) REFERENCES quizzes (quiz_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_questions_type
        CHECK (question_type IN ('MCQ', 'TRUE_FALSE', 'SHORT_ANSWER')),
    CONSTRAINT chk_questions_marks
        CHECK (marks > 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 11. QUIZ_ATTEMPTS: Records each learner attempt and score on a quiz
-- ----------------------------------------------------------------------------
CREATE TABLE quiz_attempts (
    attempt_id     INT AUTO_INCREMENT PRIMARY KEY,
    quiz_id        INT           NOT NULL,
    learner_id     INT           NOT NULL,
    attempt_number INT           NOT NULL DEFAULT 1,
    attempted_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    score          DECIMAL(5, 2) NOT NULL,
    passed         BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_quiz_attempts_unique_try UNIQUE (quiz_id, learner_id, attempt_number),
    CONSTRAINT fk_quiz_attempts_quiz
        FOREIGN KEY (quiz_id) REFERENCES quizzes (quiz_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_quiz_attempts_learner
        FOREIGN KEY (learner_id) REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_quiz_attempts_number
        CHECK (attempt_number > 0),
    CONSTRAINT chk_quiz_attempts_score
        CHECK (score >= 0.00)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 12. LESSON_PROGRESS: Tracks per-learner completion state for each lesson
-- ----------------------------------------------------------------------------
CREATE TABLE lesson_progress (
    progress_id        INT AUTO_INCREMENT PRIMARY KEY,
    learner_id         INT      NOT NULL,
    lesson_id          INT      NOT NULL,
    is_completed       BOOLEAN  NOT NULL DEFAULT FALSE,
    completion_percent INT      NOT NULL DEFAULT 0,
    last_accessed_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at       DATETIME NULL,
    CONSTRAINT uq_lesson_progress_learner_lesson UNIQUE (learner_id, lesson_id),
    CONSTRAINT fk_lesson_progress_learner
        FOREIGN KEY (learner_id) REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_lesson_progress_lesson
        FOREIGN KEY (lesson_id) REFERENCES lessons (lesson_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_lesson_progress_percent
        CHECK (completion_percent BETWEEN 0 AND 100),
    CONSTRAINT chk_lesson_progress_completion_consistency
        CHECK (
            (is_completed = FALSE AND completed_at IS NULL)
            OR (is_completed = TRUE AND completion_percent = 100 AND completed_at IS NOT NULL)
        )
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 13. CERTIFICATES: Issued upon completion of a specific enrollment
-- ----------------------------------------------------------------------------
CREATE TABLE certificates (
    certificate_id   INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id    INT         NOT NULL,
    certificate_code VARCHAR(50) NOT NULL,
    issued_date      DATE        NOT NULL,
    final_grade      VARCHAR(5)  NOT NULL,
    CONSTRAINT uq_certificates_enrollment UNIQUE (enrollment_id),
    CONSTRAINT uq_certificates_code UNIQUE (certificate_code),
    CONSTRAINT fk_certificates_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES enrollments (enrollment_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_certificates_grade
        CHECK (final_grade IN ('A+', 'A', 'B+', 'B', 'C', 'PASS'))
) ENGINE=InnoDB;
