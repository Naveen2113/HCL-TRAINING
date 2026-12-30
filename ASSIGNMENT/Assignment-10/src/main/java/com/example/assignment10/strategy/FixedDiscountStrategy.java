package com.example.assignment10.strategy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy that applies a fixed-amount discount, capped at the original amount
 * so the final payable amount never becomes negative.
 */
@Component("fixedDiscountStrategy")
public class FixedDiscountStrategy implements DiscountStrategy {

    private final double fixedAmount;

    public FixedDiscountStrategy(@Value("${assignment10.discount.fixed:100.0}") double fixedAmount) {
        if (fixedAmount < 0) {
            throw new IllegalArgumentException("Fixed discount amount must not be negative");
        }
        this.fixedAmount = fixedAmount;
    }

    @Override
    public double calculateDiscount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must not be negative");
        }
        return Math.min(amount, fixedAmount);
    }

    public double getFixedAmount() {
        return fixedAmount;
    }

    @Override
    public String getStrategyName() {
        return "Fixed Discount (" + fixedAmount + ")";
    }
}
