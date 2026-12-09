
-- =====================================================
-- DAY 23: AI INTEGRATION (MODERN JAVA + SQL)
-- SQL Database Setup and AI Query Validation
-- =====================================================

-- 1. CREATE DATABASE

CREATE DATABASE IF NOT EXISTS day23_ai_integration;

USE day23_ai_integration;


-- 2. CREATE EMPLOYEES TABLE

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(50),
    department VARCHAR(30),
    salary DECIMAL(10,2),
    experience INT
);


-- 3. INSERT EMPLOYEE RECORDS

INSERT INTO employees
(employee_id, employee_name, department, salary, experience)
VALUES
(101, 'Arun', 'IT', 60000, 3),
(102, 'Kumar', 'HR', 45000, 5),
(103, 'Priya', 'IT', 75000, 4),
(104, 'Divya', 'Finance', 55000, 6),
(105, 'Ravi', 'HR', 40000, 2),
(106, 'Meena', 'IT', 80000, 7),
(107, 'Suresh', 'Finance', 65000, 8),
(108, 'Anitha', 'HR', 50000, 4);


-- 4. VERIFY EMPLOYEE DATA

SELECT * FROM employees;


-- =====================================================
-- REPORT 1: EMPLOYEES EARNING ABOVE 50000
-- =====================================================

SELECT
    employee_id,
    employee_name,
    department,
    salary
FROM employees
WHERE salary > 50000
ORDER BY salary DESC;


-- =====================================================
-- REPORT 2: DEPARTMENT-WISE EMPLOYEE COUNT
-- AND AVERAGE SALARY
-- =====================================================

SELECT
    department,
    COUNT(*) AS total_employees,
    AVG(salary) AS average_salary
FROM employees
GROUP BY department
ORDER BY department;


-- =====================================================
-- REPORT 3: DEPARTMENTS WITH AVERAGE SALARY
-- ABOVE 50000
-- =====================================================

SELECT
    department,
    AVG(salary) AS average_salary
FROM employees
GROUP BY department
HAVING AVG(salary) > 50000
ORDER BY average_salary DESC;


-- =====================================================
-- SQL CORRECTION 1:
-- INCORRECT GROUP BY QUERY
-- =====================================================

-- Incorrect under ONLY_FULL_GROUP_BY mode:
-- SELECT department, employee_name, AVG(salary)
-- FROM employees
-- GROUP BY department;

-- Corrected query:

SELECT
    department,
    AVG(salary) AS average_salary
FROM employees
GROUP BY department;


-- =====================================================
-- SQL CORRECTION 2:
-- WHERE VS HAVING
-- =====================================================

-- Incorrect query:
-- SELECT department, AVG(salary)
-- FROM employees
-- WHERE AVG(salary) > 50000
-- GROUP BY department;

-- Corrected query:

SELECT
    department,
    AVG(salary) AS average_salary
FROM employees
GROUP BY department
HAVING AVG(salary) > 50000;


-- =====================================================
-- 5. CREATE DEPARTMENTS TABLE
-- =====================================================

CREATE TABLE departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(30),
    location VARCHAR(50)
);


-- 6. INSERT DEPARTMENT RECORDS

INSERT INTO departments
(department_id, department_name, location)
VALUES
(1, 'IT', 'Chennai'),
(2, 'HR', 'Coimbatore'),
(3, 'Finance', 'Bangalore');


-- 7. ADD DEPARTMENT ID TO EMPLOYEES

ALTER TABLE employees
ADD department_id INT;


-- 8. UPDATE EMPLOYEE DEPARTMENT IDs

UPDATE employees
SET department_id = CASE
    WHEN department = 'IT' THEN 1
    WHEN department = 'HR' THEN 2
    WHEN department = 'Finance' THEN 3
END;


-- 9. ADD DEPARTMENT WITHOUT EMPLOYEES

INSERT INTO departments
(department_id, department_name, location)
VALUES
(4, 'Legal', 'Chennai');


-- 10. VERIFY BOTH TABLES

SELECT * FROM employees;

SELECT * FROM departments;


-- =====================================================
-- REPORT 4: LEFT JOIN
-- DISPLAY ALL DEPARTMENTS AND EMPLOYEE COUNTS
-- =====================================================

SELECT
    d.department_name,
    COUNT(e.employee_id) AS total_employees
FROM departments d
LEFT JOIN employees e
    ON d.department_id = e.department_id
GROUP BY
    d.department_id,
    d.department_name
ORDER BY d.department_id;


-- =====================================================
-- JOIN VALIDATION: INNER JOIN
-- =====================================================

SELECT
    d.department_name,
    COUNT(e.employee_id) AS total_employees
FROM departments d
INNER JOIN employees e
    ON d.department_id = e.department_id
GROUP BY
    d.department_id,
    d.department_name
ORDER BY d.department_id;


-- =====================================================
-- END OF DAY 23 SQL TASK
-- =====================================================
