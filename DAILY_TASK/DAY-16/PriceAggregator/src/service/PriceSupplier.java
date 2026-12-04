
package service;

import model.SupplierPrice;

public interface PriceSupplier {

    SupplierPrice fetchPrice() throws Exception;
}
