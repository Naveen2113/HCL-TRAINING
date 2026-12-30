package com.example.assignment10.adapter;

/**
 * Target interface expected by {@link CheckoutService}.
 */
public interface PaymentProcessor {

    PaymentResult processPayment(String customerId, double amount, String currency);
}
