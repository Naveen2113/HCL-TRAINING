package com.example.assignment10.strategy;

/**
 * Strategy interface defining a common contract for interchangeable discount algorithms.
 *
 * <p>Allows {@link DiscountService} to switch discount calculation logic at runtime
 * without modifying its own code (supporting the Open/Closed Principle).
 */
public interface DiscountStrategy {

    /**
     * Calculates the discount amount to subtract from the original fee/amount.
     *
     * @param amount original non-negative amount
     * @return calculated discount amount (never negative and never exceeding {@code amount})
     */
    double calculateDiscount(double amount);

    /**
     * Returns a human-readable strategy name for logging or display.
     */
    String getStrategyName();
}
