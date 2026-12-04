
# Day 16 - Java Concurrency Essentials

## Price Aggregator

A Core Java practical project developed as part of HCL Training Day 16 to understand Java concurrency and asynchronous programming.

## 1. Project Overview

The Price Aggregator application fetches product prices from three simulated suppliers:

- Amazon
- Flipkart
- Reliance

The application demonstrates three different execution approaches:

1. Sequential execution
2. ExecutorService with Callable and Future
3. CompletableFuture asynchronous execution

It also demonstrates exception handling when one supplier fails.

## 2. Learning Objectives

- Understand Threads and Executors.
- Learn Runnable vs Callable.
- Understand Future and Future.get().
- Execute concurrent tasks using ExecutorService.
- Understand CompletableFuture.
- Use supplyAsync(), thenApply(), thenCombine().
- Use allOf() to wait for multiple tasks.
- Handle exceptions using exceptionally().
- Compare sequential and concurrent execution times.

## 3. Technologies Used

- Java
- Core Java Concurrency API
- ExecutorService
- Callable
- Future
- CompletableFuture
- System.nanoTime()

No external libraries are required.

## 4. Project Structure

PriceAggregator/
|
|-- src/
|   |-- model/
|   |-- service/
|   |-- concurrency/
|   |-- main/
|
|-- README.md
|-- .gitignore

## 5. Important Concepts

### Threads

A thread is a lightweight unit of execution within a program.

Java supports creating threads using the Thread class.

### Executors

ExecutorService manages a pool of worker threads and executes submitted tasks.

It avoids manually creating a new thread for every task.

### Runnable vs Callable

| Runnable | Callable |
|---|---|
| Does not return a result | Returns a result |
| Uses run() | Uses call() |
| Cannot declare checked exceptions | Can throw checked exceptions |

### Future

Future represents the result of an asynchronous computation.

Future.get() retrieves the result and blocks until it becomes available.

### CompletableFuture

CompletableFuture supports asynchronous programming and combining multiple tasks.

Important methods:

- supplyAsync(): Runs a task asynchronously and returns a result.
- thenApply(): Transforms a completed result.
- thenCombine(): Combines two independent results.
- allOf(): Waits for multiple CompletableFuture tasks.
- exceptionally(): Handles errors and provides a fallback result.

## 6. Project Execution Approaches

### Approach 1: Sequential Execution

All three suppliers are called one after another.

Expected execution time is approximately 4.5 seconds.

### Approach 2: ExecutorService + Callable + Future

All suppliers execute concurrently using a thread pool.

Future.get() retrieves their results.

Expected execution time is approximately 2 seconds.

### Approach 3: CompletableFuture

All suppliers execute asynchronously.

allOf() waits for all tasks.

thenApply() processes results.

thenCombine() combines results.

exceptionally() handles supplier failures.

Expected execution time is approximately 2 seconds.

Note: Actual execution time depends on system performance.

## 7. Exception Handling

The Reliance supplier can be configured to fail intentionally.

When the failure occurs:

- Amazon continues successfully.
- Flipkart continues successfully.
- Reliance reports an error.
- exceptionally() handles the failure.
- The application continues without crashing.

## 8. Real-World Applications

### Product Availability Checking

An e-commerce application can check product availability across multiple warehouses simultaneously.

CompletableFuture allows independent warehouse requests to run asynchronously.

### Bulk Notifications

A backend application can send notifications to multiple users asynchronously.

This avoids waiting for every notification to finish before processing other work.

### Spring Boot Applications

CompletableFuture can be used in backend services for parallel API calls, asynchronous operations and independent database or external service requests.

## 9. Compilation and Execution

Open Command Prompt inside the PriceAggregator folder.

Compile:

    javac -d out src\model\*.java src\service\*.java src\concurrency\*.java src\main\*.java

Run:

    java -cp out main.PriceAggregator

## 10. Expected Results

The application should display:

- Basic thread execution.
- Sequential supplier prices.
- Callable and Future supplier prices.
- CompletableFuture supplier prices.
- Execution time comparison.
- Supplier failure message.
- Successful supplier results after failure.

## 11. Timing Comparison

The expected behavior is:

| Execution Approach | Expected Time |
|---|---|
| Sequential | Around 4.5 seconds |
| ExecutorService | Around 2 seconds |
| CompletableFuture | Around 2 seconds |

These are approximate expectations, not hardcoded values.

## 12. Key Learning Outcomes

After completing this project, I learned:

1. How Java threads work.
2. How ExecutorService manages threads.
3. How Callable returns values.
4. How Future.get() blocks.
5. How CompletableFuture supports asynchronous execution.
6. How to combine multiple asynchronous tasks.
7. How to handle asynchronous failures.
8. How concurrency improves I/O-bound operations.

## Conclusion

The Price Aggregator project demonstrates how Java concurrency can improve application responsiveness and execution efficiency.

It provides practical experience with Threads, ExecutorService, Callable, Future and CompletableFuture.
