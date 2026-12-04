\# Debugging Report – Assignment 4



\## 1. Problem Identified

An intentional logical error was introduced in the calculateGrade() method. The grade B condition was changed from marks >= 70 to marks >= 60.



\## 2. Incorrect Output

Priya scored 68 marks but received grade B instead of grade C.



\## 3. Debugging Approach

\- Opened the project in Visual Studio Code.

\- Set a breakpoint inside calculateGrade().

\- Started debugging using F5.

\- Inspected the marks variable in the Variables panel.

\- Observed marks = 68.

\- Used F10 to step through the condition.

\- Identified the incorrect condition.



\## 4. Correction

Changed the condition back to marks >= 70.



\## 5. Verification

After correction, Priya received grade C. All six JUnit tests passed with zero failures.



\## 6. Learning

I learned how to set breakpoints, inspect variable values, step through code, identify logical errors, and verify corrections.

