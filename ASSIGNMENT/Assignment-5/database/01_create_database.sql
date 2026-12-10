-- ============================================================
-- File: 01_create_database.sql
-- Project: ASSIGNMENT-5-SQL-DATABASE
-- Description: Creates the student_course_db database and selects it.
-- ============================================================

-- Create the database only if it does not already exist
CREATE DATABASE IF NOT EXISTS student_course_db;

-- Switch to the newly created database
USE student_course_db;

-- Verify the currently selected database
SELECT DATABASE() AS active_database;
