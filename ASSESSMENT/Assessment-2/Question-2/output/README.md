# Output & Screenshot Preparation Guide

Run the application from `Question-2\src` using:

```cmd
cd src
javac *.java
java StudentManagementSystem
```

Capture the following 7 screenshots from your terminal output and save them in this `output/` folder:

1. **All Student Records (`01_all_students.png`)**
   - Section: `1. ALL STUDENT RECORDS`
   - Shows the 12 student records in tabular format with ID, Name, Department, Semester, Subject 1–3, Total, Average, and Percentage.

2. **Students Scoring Above 75% (`02_students_above_75.png`)**
   - Section: `2. STUDENTS SCORING ABOVE 75%`
   - Shows the 7 filtered students and total count.

3. **Overall Average and Topper (`03_average_and_topper.png`)**
   - Sections: `3. OVERALL AVERAGE PERFORMANCE` and `4. OVERALL TOPPER`
   - Shows overall average marks (`230.29 / 300.00`), overall percentage (`76.76%`), and the overall topper (`Priya Nair`).

4. **Department-wise Grouping (`04_department_grouping.png`)**
   - Section: `5. DEPARTMENT-WISE STUDENT GROUPING`
   - Shows students grouped under Civil, Computer Science, Electronics, Information Technology, and Mechanical.

5. **Sorted Student Ranking (`05_sorted_ranking.png`)**
   - Section: `6. STUDENT RANKING (SORTED BY TOTAL MARKS DESCENDING)`
   - Shows ranks 1 to 12 ordered by total marks descending.

6. **Optional Search Demonstration (`06_optional_search.png`)**
   - Section: `7. OPTIONAL STUDENT SEARCH DEMONSTRATION`
   - Shows lookup for `STU104` (found) and `STU999` (missing), including `orElse()` and `orElseGet()` outputs.

7. **Asynchronous Department-wise Report (`07_async_department_report.png`)**
   - Section: `8. ASYNCHRONOUS DEPARTMENT-WISE PERFORMANCE REPORT`
   - Shows the async start message, waiting message, department performance table, and final completion banner.
