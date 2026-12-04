
package service;

import model.SupplierPrice;

public class RelianceSupplier implements PriceSupplier {

    private boolean shouldFail;

    public RelianceSupplier(boolean shouldFail) {
        this.shouldFail = shouldFail;
    }

    @Override
    public SupplierPrice fetchPrice() throws Exception {

        System.out.println("Fetching price from Reliance...");

        Thread.sleep(1000);

        if (shouldFail) {
            throw new RuntimeException(
                "Reliance supplier is temporarily unavailable!"
            );
        }

        return new SupplierPrice("Reliance", 45500.00);
    }
}
