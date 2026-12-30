package com.example.assignment10.strategy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy that applies a percentage-based discount (e.g., 10% off tuition fee).
 */
@Component("percentageDiscountStrategy")
public class PercentageDiscountStrategy implements DiscountStrategy {

    private final double percentage;

    public PercentageDiscountStrategy(@Value("${assignment10.discount.percentage:10.0}") double percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        this.percentage = percentage;
    }

    @Override
    public double calculateDiscount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must not be negative");
        }
        return amount * (percentage / 100.0);
    }

    public double getPercentage() {
        return percentage;
    }

    @Override
    public String getStrategyName() {
        return percentage + "% Discount";
    }
}
