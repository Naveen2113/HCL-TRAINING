
# Day 17 - Java 9–21 Features and Modern APIs

## Modern Java Lab – Shape & Invoice Lab

A Core Java practical project developed as part of HCL Training Day 17 to understand modern Java language features, immutable collections and modern String APIs.

## 1. Project Overview

This project demonstrates modern Java features introduced across Java 9 to Java 21.

It uses a Shape and Invoice application to demonstrate records, sealed interfaces, pattern matching, switch expressions, text blocks and immutable collections.

## 2. Learning Objectives

- Understand Java Records.
- Use compact constructors for validation.
- Understand sealed classes and sealed interfaces.
- Use permits to restrict implementations.
- Implement pattern matching with instanceof.
- Implement pattern matching with switch.
- Understand switch expressions.
- Use text blocks for multiline templates.
- Understand local variable type inference using var.
- Use List.of(), Set.of() and Map.of().
- Understand immutable collections.
- Use modern String methods.

## 3. Technologies Used

- Java 21
- Core Java
- Records
- Sealed Interfaces
- Pattern Matching
- Switch Expressions
- Immutable Collections
- Modern String APIs

No external libraries are required.

## 4. Project Structure

ModernJavaLab/
|
|-- src/
|   |-- ModernJavaLab.java
|
|-- README.md
|-- .gitignore

## 5. Concepts Covered

### Records

Records provide a concise way to create data carrier classes.

They automatically generate:
- Constructor
- Accessor methods
- equals()
- hashCode()
- toString()

Compact constructors can be used to validate incoming values.

### Sealed Interfaces

Sealed interfaces restrict which classes or records can implement them.

The Shape interface permits:
- Circle
- Rectangle
- Triangle

### Pattern Matching

Pattern matching allows checking an object's type and accessing its value in a simpler way.

Example:

    if (value instanceof String text) {
        System.out.println(text);
    }

### Switch Expressions

Switch expressions return values directly and support pattern matching.

The Shape example calculates the area for Circle, Rectangle and Triangle using an exhaustive switch.

### Text Blocks

Text blocks use triple double quotes to create multiline strings.

They are useful for:
- Email templates
- SQL queries
- JSON messages
- Notification templates

### var Keyword

The var keyword allows local variable type inference.

It cannot be used for fields or method parameters.

### Immutable Collections

Java provides factory methods:

- List.of()
- Set.of()
- Map.of()

These create unmodifiable collections.

Attempting to modify them throws UnsupportedOperationException.

### Modern String Methods

- strip(): Removes leading and trailing whitespace.
- isBlank(): Checks whether a string is empty or contains only whitespace.
- lines(): Returns a stream of lines.
- repeat(): Repeats a string a specified number of times.

## 6. Shape & Invoice Lab

The application demonstrates:

1. Invoice creation with record validation.
2. Shape area calculation.
3. Sealed invoice status types.
4. Pattern matching with switch expressions.
5. Invoice email template using text blocks.
6. Immutable collection behavior.
7. Modern String processing.

## 7. Real-World Applications

### DTO Refactoring

Traditional DTO classes can be converted into records when their purpose is primarily to carry data.

Example:

    record StudentDTO(
        int id,
        String name,
        String email
    ) {}

This reduces boilerplate code.

### Status Management

A sealed interface can represent a restricted set of business states.

Examples:
- Paid
- Pending
- Overdue

Switch expressions can handle each status clearly.

### Notification Templates

Text blocks can be used for email and notification templates in backend applications.

### Immutable Configuration

List.of() and Map.of() can hold configuration values that should not be modified.

## 8. Compilation and Execution

Open Command Prompt inside the ModernJavaLab directory.

Compile:

    javac -d out src\ModernJavaLab.java

Run:

    java -cp out ModernJavaLab

## 9. Expected Results

The application should demonstrate:

- Record creation and validation.
- Circle, Rectangle and Triangle area calculation.
- Pattern matching.
- Invoice status handling.
- Multiline invoice email.
- Immutable collection exception.
- String processing methods.
- var keyword.

## 10. Key Learning Outcomes

After completing this project, I learned:

1. How Java records reduce boilerplate code.
2. How compact constructors validate data.
3. How sealed interfaces control permitted implementations.
4. How switch expressions return values.
5. How pattern matching simplifies type checking.
6. How text blocks simplify multiline strings.
7. How immutable collections prevent modification.
8. How modern String APIs simplify text processing.
9. How var supports local variable type inference.

## Conclusion

The Modern Java Lab demonstrates the practical use of Java 9–21 features through a Shape and Invoice application.

It provides hands-on experience with modern Java syntax, data modeling, immutable collections and pattern matching.
