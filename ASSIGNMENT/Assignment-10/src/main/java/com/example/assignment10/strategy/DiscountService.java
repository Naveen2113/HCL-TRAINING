package com.example.assignment10.strategy;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Context class for the Strategy Design Pattern.
 *
 * <p>Delegates discount calculation to whichever {@link DiscountStrategy} is provided.
 * New discount rules can be added by implementing {@link DiscountStrategy} without
 * changing this service.
 */
@Service
public class DiscountService {

    private final DiscountStrategy defaultStrategy;

    public DiscountService(@Qualifier("noDiscountStrategy") DiscountStrategy defaultStrategy) {
        if (defaultStrategy == null) {
            throw new IllegalArgumentException("Default DiscountStrategy must not be null");
        }
        this.defaultStrategy = defaultStrategy;
    }

    public double calculateDiscount(double amount) {
        return calculateDiscount(amount, defaultStrategy);
    }

    public double calculateDiscount(double amount, DiscountStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("DiscountStrategy must not be null");
        }
        return strategy.calculateDiscount(amount);
    }

    public double calculateFinalAmount(double amount) {
        return calculateFinalAmount(amount, defaultStrategy);
    }

    public double calculateFinalAmount(double amount, DiscountStrategy strategy) {
        double discount = calculateDiscount(amount, strategy);
        return amount - discount;
    }
}
