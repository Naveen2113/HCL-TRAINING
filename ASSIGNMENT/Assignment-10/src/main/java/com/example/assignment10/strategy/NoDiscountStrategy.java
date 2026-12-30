package com.example.assignment10.strategy;

import org.springframework.stereotype.Component;

/**
 * Concrete Strategy that applies no discount.
 */
@Component("noDiscountStrategy")
public class NoDiscountStrategy implements DiscountStrategy {

    @Override
    public double calculateDiscount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must not be negative");
        }
        return 0.0;
    }

    @Override
    public String getStrategyName() {
        return "No Discount";
    }
}
