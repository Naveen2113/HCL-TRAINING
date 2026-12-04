
package concurrency;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

import model.SupplierPrice;
import service.PriceSupplier;

public class CompletableFutureExecutor {

    public static List<SupplierPrice> execute(
            List<PriceSupplier> suppliers) {

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {

            System.out.println("\n--- COMPLETABLE FUTURE EXECUTION ---");

            List<CompletableFuture<SupplierPrice>> futures =
                    new ArrayList<>();

            for (PriceSupplier supplier : suppliers) {

                CompletableFuture<SupplierPrice> future =
                        CompletableFuture.supplyAsync(() -> {

                            try {
                                return supplier.fetchPrice();

                            } catch (Exception e) {
                                throw new CompletionException(e);
                            }

                        }, executor).exceptionally(ex -> {

                            Throwable cause = ex.getCause();

                            String message = cause != null
                                    ? cause.getMessage()
                                    : ex.getMessage();

                            System.out.println(
                                "Supplier failed: " + message
                            );

                            return null;
                        });

                futures.add(future);
            }

            // allOf() waits for every supplier to complete.
            CompletableFuture<Void> allTasks =
                    CompletableFuture.allOf(
                        futures.toArray(new CompletableFuture[0])
                    );

            // thenApply() processes all completed results.
            CompletableFuture<List<SupplierPrice>> allPrices =
                    allTasks.thenApply(v -> {

                        List<SupplierPrice> results =
                                new ArrayList<>();

                        for (CompletableFuture<SupplierPrice> future
                                : futures) {

                            SupplierPrice price = future.join();

                            if (price != null) {
                                results.add(price);
                            }
                        }

                        return results;
                    });

            // thenCombine() combines two asynchronous results.
            CompletableFuture<Integer> successfulCount =
                    allPrices.thenApply(List::size);

            CompletableFuture<String> summary =
                    allPrices.thenCombine(
                        successfulCount,
                        (prices, count) ->
                            "Successfully fetched " + count +
                            " supplier prices."
                    );

            List<SupplierPrice> results = allPrices.join();

            System.out.println(summary.join());

            return results;

        } finally {

            executor.shutdown();
        }
    }
}
