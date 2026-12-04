
package service;

import model.SupplierPrice;

public class AmazonSupplier implements PriceSupplier {

    @Override
    public SupplierPrice fetchPrice() throws Exception {

        System.out.println("Fetching price from Amazon...");

        Thread.sleep(1500);

        return new SupplierPrice("Amazon", 45000.00);
    }
}
