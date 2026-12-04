
package main;

import java.util.Arrays;
import java.util.List;

import model.SupplierPrice;

import service.PriceSupplier;
import service.AmazonSupplier;
import service.FlipkartSupplier;
import service.RelianceSupplier;

import concurrency.SequentialExecutor;
import concurrency.CallableFutureExecutor;
import concurrency.CompletableFutureExecutor;

public class PriceAggregator {

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("       PRICE AGGREGATOR PROJECT");
        System.out.println("       DAY 16 - CONCURRENCY");
        System.out.println("======================================");

        // Demonstrating basic Thread creation.
        demonstrateThread();

        // Normal suppliers for timing comparison.
        List<PriceSupplier> suppliers = Arrays.asList(
            new AmazonSupplier(),
            new FlipkartSupplier(),
            new RelianceSupplier(false)
        );

        // 1. Sequential execution.
        long start = System.nanoTime();

        List<SupplierPrice> sequentialResults =
                SequentialExecutor.execute(suppliers);

        long sequentialTime = System.nanoTime() - start;

        displayResults("SEQUENTIAL RESULTS", sequentialResults);

        // 2. ExecutorService + Callable + Future.
        start = System.nanoTime();

        List<SupplierPrice> callableResults =
                CallableFutureExecutor.execute(suppliers);

        long callableTime = System.nanoTime() - start;

        displayResults("CALLABLE + FUTURE RESULTS", callableResults);

        // 3. CompletableFuture.
        start = System.nanoTime();

        List<SupplierPrice> asyncResults =
                CompletableFutureExecutor.execute(suppliers);

        long asyncTime = System.nanoTime() - start;

        displayResults("COMPLETABLE FUTURE RESULTS", asyncResults);

        // Timing comparison.
        System.out.println("\n======================================");
        System.out.println("         TIMING COMPARISON");
        System.out.println("======================================");

        System.out.printf("%-30s %12s%n",
                "Execution Approach", "Time (ms)");

        System.out.println("----------------------------------------------");

        System.out.printf("%-30s %12.2f%n",
                "Sequential",
                sequentialTime / 1_000_000.0);

        System.out.printf("%-30s %12.2f%n",
                "ExecutorService + Callable",
                callableTime / 1_000_000.0);

        System.out.printf("%-30s %12.2f%n",
                "CompletableFuture",
                asyncTime / 1_000_000.0);

        System.out.println("======================================");

        // Demonstrate supplier failure separately.
        demonstrateFailure();

        System.out.println("\nDay-16 project completed successfully!");
    }

    // Basic Thread demonstration.
    private static void demonstrateThread() {

        System.out.println("\n--- BASIC THREAD DEMO ---");

        Thread thread = new Thread(() -> {

            System.out.println(
                "Thread is running: " +
                Thread.currentThread().getName()
            );

        });

        thread.start();

        try {
            thread.join();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    // Display supplier results.
    private static void displayResults(
            String heading,
            List<SupplierPrice> results) {

        System.out.println("\n--- " + heading + " ---");

        if (results.isEmpty()) {
            System.out.println("No supplier results available.");
            return;
        }

        double total = 0;

        for (SupplierPrice price : results) {

            System.out.println(price);

            total += price.getPrice();
        }

        System.out.printf("Total price: Rs. %.2f%n", total);
    }

    // Demonstrate exceptionally() when a supplier fails.
    private static void demonstrateFailure() {

        System.out.println("\n======================================");
        System.out.println("      FAILURE HANDLING DEMO");
        System.out.println("======================================");

        List<PriceSupplier> failingSuppliers = Arrays.asList(
            new AmazonSupplier(),
            new FlipkartSupplier(),
            new RelianceSupplier(true)
        );

        List<SupplierPrice> results =
                CompletableFutureExecutor.execute(failingSuppliers);

        displayResults("SUCCESSFUL RESULTS AFTER FAILURE",
                results);

        System.out.println(
            "Application continued even after supplier failure."
        );
    }
}
