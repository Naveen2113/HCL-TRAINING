package com.example.assignment10.adapter;

import org.springframework.stereotype.Service;

/**
 * Client service that depends only on the {@link PaymentProcessor} abstraction.
 *
 * <p>Because it uses the target interface instead of {@link ThirdPartyPaymentGateway}
 * directly, external payment providers can be swapped or replaced with zero changes
 * to checkout logic.
 */
@Service
public class CheckoutService {

    private final PaymentProcessor paymentProcessor;

    public CheckoutService(PaymentProcessor paymentProcessor) {
        if (paymentProcessor == null) {
            throw new IllegalArgumentException("PaymentProcessor must not be null");
        }
        this.paymentProcessor = paymentProcessor;
    }

    public PaymentResult checkout(String customerId, double amount, String currency) {
        return paymentProcessor.processPayment(customerId, amount, currency);
    }
}
