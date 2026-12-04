
package concurrency;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

import model.SupplierPrice;
import service.PriceSupplier;

public class CallableFutureExecutor {

    public static List<SupplierPrice> execute(
            List<PriceSupplier> suppliers) {

        List<SupplierPrice> results = new ArrayList<>();

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {

            System.out.println("\n--- EXECUTOR SERVICE + CALLABLE ---");

            List<Future<SupplierPrice>> futures =
                    new ArrayList<>();

            for (PriceSupplier supplier : suppliers) {

                Callable<SupplierPrice> task =
                        () -> supplier.fetchPrice();

                futures.add(executor.submit(task));
            }

            for (Future<SupplierPrice> future : futures) {

                try {
                    SupplierPrice price = future.get();

                    results.add(price);

                } catch (ExecutionException e) {

                    System.out.println(
                        "Supplier failed: " +
                        e.getCause().getMessage()
                    );
                }
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            System.out.println("Execution interrupted.");

        } finally {

            executor.shutdown();
        }

        return results;
    }
}
