
package model;

public class SupplierPrice {

    private String supplierName;
    private double price;

    public SupplierPrice(String supplierName, double price) {
        this.supplierName = supplierName;
        this.price = price;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return supplierName + " : Rs. " + price;
    }
}
