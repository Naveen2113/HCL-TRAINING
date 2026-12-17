-- ============================================================================
-- LMS Backend - PostgreSQL Database Initialization Script
-- ============================================================================
-- Run this script as a PostgreSQL superuser (e.g., postgres):
--   psql -U postgres -h localhost -p 5432 -f database/00_create_database.sql
--
-- Note: Tables, constraints, foreign keys, and indexes are automatically
-- created and updated by Hibernate (spring.jpa.hibernate.ddl-auto=update)
-- in the 'dev' profile when the Spring Boot application starts.
-- ============================================================================

-- Create the database if you have not created it yet:
CREATE DATABASE lms_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'English_India.1252'
    LC_CTYPE = 'English_India.1252' 
    TEMPLATE = template0;

-- Verify connection (optional when running interactively in psql):
-- \c lms_db
