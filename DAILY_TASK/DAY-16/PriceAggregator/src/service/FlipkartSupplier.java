
package service;

import model.SupplierPrice;

public class FlipkartSupplier implements PriceSupplier {

    @Override
    public SupplierPrice fetchPrice() throws Exception {

        System.out.println("Fetching price from Flipkart...");

        Thread.sleep(2000);

        return new SupplierPrice("Flipkart", 44000.00);
    }
}
