# AI Usage and Validation Log

## Day 23 – AI Integration (Modern Java + SQL)

### 1. Java Stream Pipeline Validation

#### Pipeline 1: Filter Employees by Salary

- **Requirement:** Find employees earning more than ₹50,000.
- **AI-generated approach:** Used `filter()` to select employees.
- **Expected result:** 4 employees.
- **Validation:** Compared the output with the original employee dataset.
- **Status:** Verified successfully.

#### Pipeline 2: Average Salary by Department

- **Requirement:** Calculate the average salary for each department.
- **AI-generated approach:** Used `groupingBy()` and `averagingDouble()`.
- **Expected result:**
  - IT: 71666.67
  - HR: 42500.00
  - Finance: 55000.00
- **Validation:** Checked the calculations manually.
- **Status:** Verified successfully.

#### Pipeline 3: Top 3 Highest-Paid Employees

- **Requirement:** Find the three employees with the highest salaries.
- **AI-generated approach:** Used `sorted()`, `reversed()` and `limit(3)`.
- **Expected result:** Meena, Priya and Arun.
- **Validation:** Compared salary order and employee count.
- **Status:** Verified successfully.

### 2. Java AI Corrections

#### Correction 1: Incorrect Sorting Direction

- **Issue:** Sorting without `reversed()` returns the lowest salaries first.
- **Correction:** Added `reversed()` to the comparator.
- **Result:** Highest-paid employees appear first.

#### Correction 2: Incorrect Average Calculation Risk

- **Issue:** Calculating a department average using an incorrect grouping or collector can produce misleading results.
- **Correction:** Used `groupingBy()` with `averagingDouble()`.
- **Result:** Each department receives its own correct average.

### 3. Verification Approach

All Java Stream outputs were compared against the six known employee records and manually calculated expected results.

### 4. SQL Report Validation

#### Report 1: Employees Earning Above ₹50,000

- **Requirement:** Display employees whose salary is greater than ₹50,000.
- **AI-generated approach:** Used `WHERE` and `ORDER BY`.
- **Expected result:** 5 employee records.
- **Validation:** Compared the returned employees against the sample dataset.
- **Status:** Verified successfully.

#### Report 2: Department-wise Salary Analysis

- **Requirement:** Display employee count and average salary for each department.
- **AI-generated approach:** Used `GROUP BY`, `COUNT()` and `AVG()`.
- **Expected result:**
  - Finance: 2 employees, average ₹60,000.
  - HR: 3 employees, average ₹45,000.
  - IT: 3 employees, average ₹71,666.67.
- **Validation:** Manually calculated each department's average salary.
- **Status:** Verified successfully.

#### Report 3: Departments with Average Salary Above ₹50,000

- **Requirement:** Display departments with an average salary greater than ₹50,000.
- **AI-generated approach:** Used `GROUP BY` and `HAVING`.
- **Expected result:** IT and Finance.
- **Validation:** Compared the average salary of each department.
- **Status:** Verified successfully.

### 5. SQL AI Corrections

#### Correction 1: Missing GROUP BY Column Validation

- **Issue:** Selecting `employee_name` without grouping or aggregating it causes an error under MySQL `ONLY_FULL_GROUP_BY`.
- **Correction:** Removed `employee_name` from the department-level aggregation.
- **Result:** Query returns valid department-wise results.

#### Correction 2: Incorrect WHERE Instead of HAVING

- **Issue:** Using `AVG(salary)` inside `WHERE` causes an aggregate-function error.
- **Correction:** Replaced `WHERE` with `HAVING`.
- **Result:** Only departments with average salary above ₹50,000 are displayed.

### 6. Overall Verification

| Category | Completed |
|---|---|
| Java Stream Pipelines |# AI Usage and Validation Log

## Day 23 – AI Integration (Modern Java + SQL)

### Objective

To understand how AI can assist in generating Java Stream pipelines and SQL queries, and how to validate AI-generated code using known datasets and expected results.

## 1. Java Stream Pipeline Validation

### Pipeline 1: Filter Employees by Salary

- **Requirement:** Find employees earning more than ₹50,000.
- **AI-generated approach:** Used `stream()`, `filter()` and `collect()`.
- **Expected result:** 4 employees.
- **Validation:** Compared the output with the original employee dataset.
- **Status:** Verified successfully.

### Pipeline 2: Average Salary by Department

- **Requirement:** Calculate average salary for each department.
- **AI-generated approach:** Used `groupingBy()` and `averagingDouble()`.
- **Expected result:**
  - IT: ₹71,666.67
  - HR: ₹42,500.00
  - Finance: ₹55,000.00
- **Validation:** Manually calculated the average salary for each department.
- **Status:** Verified successfully.

### Pipeline 3: Top 3 Highest-Paid Employees

- **Requirement:** Find the three employees with the highest salaries.
- **AI-generated approach:** Used `sorted()`, `reversed()` and `limit(3)`.
- **Expected result:**
  1. Meena – ₹80,000
  2. Priya – ₹75,000
  3. Arun – ₹60,000
- **Validation:** Checked descending salary order and result count.
- **Status:** Verified successfully.

## 2. Java AI Corrections

### Correction 1: Incorrect Sorting Direction

- **Issue:** Sorting without `reversed()` returns the lowest salaries first.
- **Correction:** Added `reversed()` to the comparator.
- **Result:** Highest-paid employees appear first.

### Correction 2: Incorrect Average Calculation Risk

- **Issue:** An incorrect grouping or collector can produce misleading department averages.
- **Correction:** Used `groupingBy()` with `averagingDouble()`.
- **Result:** Each department receives its correct average salary.

## 3. SQL Report Validation

### Report 1: Employees Earning Above ₹50,000

- **Requirement:** Display employees whose salary is greater than ₹50,000.
- **AI-generated approach:** Used `WHERE` and `ORDER BY`.
- **Expected result:** 5 employees.
- **Validation:** Compared returned records against the sample dataset.
- **Status:** Verified successfully.

### Report 2: Department-wise Salary Analysis

- **Requirement:** Display employee count and average salary for each department.
- **AI-generated approach:** Used `GROUP BY`, `COUNT()` and `AVG()`.
- **Expected result:**
  - Finance: 2 employees, ₹60,000 average.
  - HR: 3 employees, ₹45,000 average.
  - IT: 3 employees, ₹71,666.67 average.
- **Validation:** Manually calculated each department's average.
- **Status:** Verified successfully.

### Report 3: Departments with Average Salary Above ₹50,000

- **Requirement:** Display departments with an average salary greater than ₹50,000.
- **AI-generated approach:** Used `GROUP BY` and `HAVING`.
- **Expected result:** IT and Finance.
- **Validation:** Compared department averages against the condition.
- **Status:** Verified successfully.

### Report 4: Department-wise Employee Count Using LEFT JOIN

- **Requirement:** Display all departments, including departments without employees.
- **AI-generated approach:** Used `LEFT JOIN` between employees and departments.
- **Expected result:**
  - IT: 3 employees.
  - HR: 3 employees.
  - Finance: 2 employees.
  - Legal: 0 employees.
- **Validation:** Compared the result with both database tables.
- **Status:** Verified successfully.

## 4. SQL AI Corrections

### Correction 1: Missing GROUP BY Column

- **Issue:** Selecting `employee_name` without grouping or aggregating it causes an error under MySQL `ONLY_FULL_GROUP_BY`.
- **Correction:** Removed `employee_name` from the department-level aggregation.
- **Result:** The query returns valid department-wise results.

### Correction 2: Incorrect WHERE Instead of HAVING

- **Issue:** Using `AVG(salary)` inside `WHERE` causes an aggregate-function error.
- **Correction:** Replaced `WHERE` with `HAVING`.
- **Result:** Only departments with average salary above ₹50,000 are displayed.

### Correction 3: Incorrect JOIN Type

- **Issue:** Using `INNER JOIN` excludes departments without matching employees.
- **Correction:** Replaced `INNER JOIN` with `LEFT JOIN`.
- **Result:** All four departments are displayed, including Legal with zero employees.

## 5. Validation Summary

| Category | Result |
|---|---|
| Java Stream Pipelines | 3 |
| Java Corrections | 2 |
| SQL Reports | 4 |
| SQL Corrections | 3 |
| Java Sample Employees | 6 |
| SQL Sample Employees | 8 |
| SQL Departments | 4 |

## 6. Verification Approach

- Compared Java Stream outputs against known employee records.
- Manually calculated department-wise salary averages.
- Checked SQL result counts against expected row counts.
- Tested filtering conditions and sorting order.
- Compared INNER JOIN and LEFT JOIN results.
- Corrected common aggregation and grouping mistakes.

## 7. Conclusion

This exercise helped me understand how AI can assist with Java Stream operations and SQL report generation.

I also learned to validate generated code, identify incorrect sorting, understand SQL aggregation rules, select the appropriate JOIN type, and correct common SQL errors.

Every accepted output was checked against the expected results before considering the task complete. 3 |
| Java Corrections | 2 |
| SQL Reports | 3 |
| SQL Corrections | 2 |
| Sample Java Employees | 6 |
| Sample SQL Employees | 8 |

All reports were checked against known sample data and expected results before accepting the output.

### 7. Conclusion

This exercise helped me understand how AI can assist in generating Java Stream pipelines and SQL reports. I also learned to validate AI-generated code, identify common mistakes, and correct queries to obtain accurate results.

