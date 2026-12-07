
-- Day 19 - Sample Data
-- Insert departments and employees

USE day19_crud;

-- Insert 20 departments

INSERT INTO departments
(department_name, location, budget, is_active)
VALUES
('Human Resources', 'Chennai', 500000, TRUE),
('Information Technology', 'Bangalore', 1200000, TRUE),
('Finance', 'Mumbai', 800000, TRUE),
('Marketing', 'Chennai', 650000, TRUE),
('Sales', 'Coimbatore', 750000, TRUE),
('Operations', 'Hyderabad', 900000, TRUE),
('Research', 'Bangalore', 1500000, TRUE),
('Customer Support', 'Chennai', 400000, TRUE),
('Administration', 'Delhi', 550000, TRUE),
('Security', 'Mumbai', 300000, TRUE),
('Development', 'Bangalore', 1800000, TRUE),
('Testing', 'Chennai', 700000, TRUE),
('Design', 'Hyderabad', 600000, TRUE),
('Legal', 'Delhi', 450000, TRUE),
('Logistics', 'Coimbatore', 500000, TRUE),
('Training', 'Chennai', 350000, TRUE),
('Procurement', 'Mumbai', 650000, TRUE),
('Analytics', 'Bangalore', 950000, TRUE),
('Quality Assurance', 'Hyderabad', 720000, TRUE),
('Public Relations', 'Delhi', 380000, TRUE);

-- Insert 30 employees

INSERT INTO employees
(first_name, last_name, email, salary, hire_date,
 is_active, department_id, phone)
VALUES
('Arun', 'Kumar', 'arun@gmail.com', 45000, '2022-01-15', TRUE, 2, '9876500001'),
('Anitha', 'Ravi', 'anitha@gmail.com', 55000, '2021-03-10', TRUE, 1, '9876500002'),
('Bala', 'Krishnan', 'bala@gmail.com', 35000, '2023-06-20', TRUE, 3, '9876500003'),
('Ashwin', 'Raj', 'ashwin@gmail.com', 65000, '2020-07-12', TRUE, 2, '9876500004'),
('Divya', 'Sharma', 'divya@gmail.com', 48000, '2022-09-05', TRUE, 4, '9876500005'),
('Karthik', 'Suresh', 'karthik@gmail.com', 75000, '2019-02-18', TRUE, 5, '9876500006'),
('Priya', 'Devi', 'priya@gmail.com', 52000, '2021-11-25', TRUE, 6, '9876500007'),
('Ajay', 'Kumar', 'ajay@gmail.com', 40000, '2023-04-14', TRUE, 7, '9876500008'),
('Meena', 'Lakshmi', 'meena@gmail.com', 60000, '2020-12-01', TRUE, 8, '9876500009'),
('Vijay', 'Rajan', 'vijay@gmail.com', 85000, '2018-08-22', TRUE, 11, '9876500010'),
('Aarthi', 'Mohan', 'aarthi@gmail.com', 47000, '2022-05-17', TRUE, 12, '9876500011'),
('Rahul', 'Verma', 'rahul@gmail.com', 95000, '2017-10-09', TRUE, 2, '9876500012'),
('Sneha', 'Patel', 'sneha@gmail.com', 58000, '2021-06-30', TRUE, 13, '9876500013'),
('Manoj', 'Kumar', 'manoj@gmail.com', 32000, '2024-01-08', TRUE, 14, '9876500014'),
('Akash', 'Reddy', 'akash@gmail.com', 72000, '2020-03-19', TRUE, 15, '9876500015'),
('Nisha', 'Thomas', 'nisha@gmail.com', 43000, '2023-02-11', TRUE, 16, '9876500016'),
('Arunima', 'Das', 'arunima@gmail.com', 68000, '2021-08-16', TRUE, 17, '9876500017'),
('Sanjay', 'Rao', 'sanjay@gmail.com', 90000, '2019-09-23', TRUE, 18, '9876500018'),
('Anand', 'Kumar', 'anand@gmail.com', 51000, '2022-04-04', TRUE, 19, '9876500019'),
('Asha', 'Nair', 'asha@gmail.com', 62000, '2020-06-15', TRUE, 20, '9876500020'),
('Deepak', 'Raj', 'deepak@gmail.com', 39000, '2023-07-21', TRUE, 2, '9876500021'),
('Pavithra', 'S', 'pavithra@gmail.com', 56000, '2021-01-13', TRUE, 3, '9876500022'),
('Surya', 'Prakash', 'surya@gmail.com', 78000, '2019-05-27', TRUE, 5, '9876500023'),
('Akila', 'Devi', 'akila@gmail.com', 46000, '2022-10-02', TRUE, 4, '9876500024'),
('Gokul', 'Nath', 'gokul@gmail.com', 34000, '2024-03-12', TRUE, 6, NULL),
('Ramya', 'Balan', 'ramya@gmail.com', 67000, '2020-11-18', TRUE, 11, '9876500026'),
('Hari', 'Krishnan', 'hari@gmail.com', 49000, '2022-02-07', TRUE, 12, NULL),
('Swetha', 'Ravi', 'swetha@gmail.com', 82000, '2018-12-14', TRUE, 7, '9876500028'),
('Pranav', 'Kumar', 'pranav@gmail.com', 41000, '2023-08-29', FALSE, 8, '9876500029'),
('Keerthana', 'Raj', 'keerthana@gmail.com', 59000, '2021-04-26', TRUE, 18, '9876500030');

-- Check inserted records

SELECT COUNT(*) AS total_departments FROM departments;

SELECT COUNT(*) AS total_employees FROM employees;

SELECT * FROM departments;

SELECT * FROM employees;
