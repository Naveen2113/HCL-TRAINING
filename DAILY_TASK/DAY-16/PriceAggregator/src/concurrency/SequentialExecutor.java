
package concurrency;

import java.util.List;
import java.util.ArrayList;

import model.SupplierPrice;
import service.PriceSupplier;

public class SequentialExecutor {

    public static List<SupplierPrice> execute(
            List<PriceSupplier> suppliers) {

        List<SupplierPrice> results = new ArrayList<>();

        System.out.println("\n--- SEQUENTIAL EXECUTION ---");

        for (PriceSupplier supplier : suppliers) {

            try {
                results.add(supplier.fetchPrice());

            } catch (Exception e) {
                System.out.println("Supplier failed: " + e.getMessage());
            }
        }

        return results;
    }
}
