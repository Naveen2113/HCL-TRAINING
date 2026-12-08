
-- ============================================
-- DAY 21: VIEWS, INDEXING AND CONSTRAINTS
-- Database: day21_crud
-- ============================================

USE day21_crud;

-- ============================================
-- 1. CHECK EXISTING TABLES
-- ============================================

SHOW TABLES;

DESCRIBE departments;
DESCRIBE employees;

-- ============================================
-- 2. ADD CHECK CONSTRAINTS
-- ============================================

-- Department budget cannot be negative
ALTER TABLE departments
ADD CONSTRAINT chk_department_budget
CHECK (budget >= 0);

-- Employee salary must be greater than zero
ALTER TABLE employees
ADD CONSTRAINT chk_employee_salary
CHECK (salary > 0);

-- ============================================
-- 3. FOREIGN KEY WITH CASCADE
-- ============================================

-- Remove the existing foreign key
ALTER TABLE employees
DROP FOREIGN KEY fk_employee_department;

-- Recreate foreign key with ON DELETE CASCADE
ALTER TABLE employees
ADD CONSTRAINT fk_employee_department
FOREIGN KEY (department_id)
REFERENCES departments(department_id)
ON DELETE CASCADE
ON UPDATE CASCADE;

-- ============================================
-- 4. VERIFY CONSTRAINTS
-- ============================================

SHOW CREATE TABLE departments;

SHOW CREATE TABLE employees;

-- ============================================
-- 5. TEST INVALID DATA
-- ============================================

-- TEST 1: Negative department budget
-- Expected: CHECK constraint error

INSERT INTO departments
(department_name, location, budget)
VALUES
('Invalid Department', 'Chennai', -5000);


-- TEST 2: Zero employee salary
-- Expected: CHECK constraint error

INSERT INTO employees
(first_name, last_name, email, salary, hire_date, department_id)
VALUES
('Test', 'Employee', 'test_salary@example.com',
 0, '2026-12-08', 1);


-- TEST 3: NULL employee first name
-- Expected: NOT NULL constraint error

INSERT INTO employees
(first_name, last_name, email, salary, hire_date, department_id)
VALUES
(NULL, 'Employee', 'test_null@example.com',
 30000, '2026-12-08', 1);


-- TEST 4: Invalid department ID
-- Expected: FOREIGN KEY constraint error

INSERT INTO employees
(first_name, last_name, email, salary, hire_date, department_id)
VALUES
('Test', 'ForeignKey', 'test_fk@example.com',
 30000, '2026-12-08', 99999);


-- TEST 5: Duplicate email
-- Expected: UNIQUE constraint error
-- Uses an existing employee email.

INSERT INTO employees
(first_name, last_name, email, salary, hire_date, department_id)
SELECT
'Test', 'Duplicate', email, 30000, CURRENT_DATE, department_id
FROM employees
LIMIT 1;


-- TEST 6: Duplicate department name
-- Expected: UNIQUE constraint error

INSERT INTO departments
(department_name, location, budget)
SELECT department_name, 'Test Location', 10000
FROM departments
LIMIT 1;


-- ============================================
-- 6. EXPLAIN BEFORE INDEXING
-- ============================================

EXPLAIN
SELECT employee_id, first_name, last_name, salary
FROM employees
WHERE department_id = 1
AND is_active = TRUE;


-- ============================================
-- 7. CREATE TWO JUSTIFIED INDEXES
-- ============================================

-- Index 1: Composite index
-- Helps queries filtering by department and active status.

CREATE INDEX idx_employee_department_status
ON employees(department_id, is_active);


-- Index 2: Hire date index
-- Helps find employees based on joining date.

CREATE INDEX idx_employee_hire_date
ON employees(hire_date);


-- ============================================
-- 8. EXPLAIN AFTER INDEXING
-- ============================================

EXPLAIN
SELECT employee_id, first_name, last_name, salary
FROM employees FORCE INDEX (idx_employee_department_status)
WHERE department_id = 1
AND is_active = TRUE;


-- Verify indexes
SHOW INDEX FROM employees;


-- ============================================
-- 9. CREATE REPORTING VIEW
-- ============================================

CREATE VIEW vw_department_employee_report AS
SELECT
    d.department_id,
    d.department_name,
    d.location,
    d.budget,
    COUNT(e.employee_id) AS total_employees,
    COALESCE(AVG(e.salary), 0) AS average_salary,
    COALESCE(SUM(e.salary), 0) AS total_salary
FROM departments d
LEFT JOIN employees e
ON d.department_id = e.department_id
GROUP BY
    d.department_id,
    d.department_name,
    d.location,
    d.budget;


-- View the report
SELECT * FROM vw_department_employee_report;



-- ============================================
-- 10. TEST CASCADING DELETE SAFELY
-- ============================================

-- Create a temporary department

INSERT INTO departments
(department_name, location, budget)
VALUES
('Cascade Test Department', 'Chennai', 50000);

-- Store its generated ID

SET @test_department_id = LAST_INSERT_ID();

-- Create an employee in that department

INSERT INTO employees
(first_name, last_name, email, salary, hire_date, department_id)
VALUES
('Cascade', 'Tester', 'cascade_test@example.com',
 35000, CURRENT_DATE, @test_department_id);

-- Verify employee exists

SELECT *
FROM employees
WHERE department_id = @test_department_id;

-- Delete the test department

DELETE FROM departments
WHERE department_id = @test_department_id;

-- Verify employee was automatically deleted

SELECT *
FROM employees
WHERE department_id = @test_department_id;

-- Expected: Empty result


-- ============================================
-- END OF DAY 21
-- ============================================
