
-- Day 19 - CRUD Operations Practice

USE day19_crud;

-- 1. Display all employees earning above 50000

SELECT *
FROM employees
WHERE salary > 50000;


-- 2. Find employees earning between 40000 and 70000

SELECT *
FROM employees
WHERE salary BETWEEN 40000 AND 70000;


-- 3. Find employees whose first name starts with A

SELECT *
FROM employees
WHERE first_name LIKE 'A%';


-- 4. Find employees whose first name ends with a

SELECT *
FROM employees
WHERE first_name LIKE '%a';


-- 5. Find employees in departments 2, 3 and 5

SELECT *
FROM employees
WHERE department_id IN (2, 3, 5);


-- 6. Find employees without phone numbers

SELECT *
FROM employees
WHERE phone IS NULL;


-- 7. Find employees hired after January 1, 2022

SELECT *
FROM employees
WHERE hire_date > '2022-01-01';


-- 8. Find active employees

SELECT *
FROM employees
WHERE is_active = TRUE;


-- 9. Display employees by salary in descending order

SELECT *
FROM employees
ORDER BY salary DESC;


-- 10. Display the five highest-paid employees

SELECT *
FROM employees
ORDER BY salary DESC
LIMIT 5;


-- 11. Find employees earning between 30000 and 60000
-- who belong to department 2 or 4

SELECT *
FROM employees
WHERE salary BETWEEN 30000 AND 60000
AND department_id IN (2, 4);


-- 12. Find employees whose first name starts with A
-- and sort their names alphabetically

SELECT *
FROM employees
WHERE first_name LIKE 'A%'
ORDER BY first_name ASC;


-- INSERT practice

INSERT INTO employees
(first_name, last_name, email, salary, hire_date,
 is_active, department_id, phone)
VALUES
('Test', 'Employee', 'test.employee@gmail.com',
 30000, '2025-01-10', TRUE, 2, '9876500099');


-- Verify inserted record

SELECT *
FROM employees
WHERE email = 'test.employee@gmail.com';


-- UPDATE practice

UPDATE employees
SET salary = 50000
WHERE employee_id = 1;

SELECT *
FROM employees
WHERE employee_id = 1;


-- DELETE practice

DELETE FROM employees
WHERE email = 'test.employee@gmail.com';

SELECT *
FROM employees
WHERE email = 'test.employee@gmail.com';


-- SAFE TRANSACTION PRACTICE

START TRANSACTION;

SELECT employee_id, first_name, salary
FROM employees
WHERE employee_id = 2;

UPDATE employees
SET salary = salary + 5000
WHERE employee_id = 2;

SELECT employee_id, first_name, salary
FROM employees
WHERE employee_id = 2;

-- Undo the temporary salary change

ROLLBACK;

-- Verify original salary

SELECT employee_id, first_name, salary
FROM employees
WHERE employee_id = 2;


-- Final record verification

SELECT COUNT(*) AS total_employees
FROM employees;

SELECT COUNT(*) AS total_departments
FROM departments;
