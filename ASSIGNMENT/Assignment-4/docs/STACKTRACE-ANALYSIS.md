\# Stack Trace Analysis – Assignment 4



\## 1. Exception Type

NullPointerException.



\## 2. Problem Statement

The program attempted to call the length() method on a String variable whose value was null.



\## 3. Actual Error

`java.lang.NullPointerException: Cannot invoke "String.length()" because "studentName" is null`



Source location: `StackTraceDemo.java:11`



\## 4. Root Cause

The studentName variable was initialized with null instead of a valid String value.



\## 5. Debugging Approach

\- Read the exception type in the stack trace.

\- Identified the method and source-code line.

\- Inspected the studentName variable.

\- Confirmed that its value was null.

\- Identified the method call on the null reference as the cause.



\## 6. Correction

Initialized the variable with a valid String value and added a null check before calling length().



\## 7. Learning

I learned how to read Java stack traces, identify exception types, locate the source-code line, inspect variables, and determine the next debugging step.

