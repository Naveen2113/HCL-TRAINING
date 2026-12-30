package com.example.assignment10.adapter;

import org.springframework.stereotype.Component;

/**
 * Adapter that bridges {@link PaymentProcessor} (our application's target interface)
 * to {@link ThirdPartyPaymentGateway} (an incompatible external API).
 *
 * <p>Converts decimal amount to integer cents, normalizes the currency code, reorders
 * parameters, and translates the gateway's raw status string into a {@link PaymentResult}.
 */
@Component
public class PaymentGatewayAdapter implements PaymentProcessor {

    private final ThirdPartyPaymentGateway gateway;

    public PaymentGatewayAdapter(ThirdPartyPaymentGateway gateway) {
        if (gateway == null) {
            throw new IllegalArgumentException("ThirdPartyPaymentGateway must not be null");
        }
        this.gateway = gateway;
    }

    @Override
    public PaymentResult processPayment(String customerId, double amount, String currency) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be blank");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency must not be blank");
        }

        int amountInCents = (int) Math.round(amount * 100.0);
        String normalizedCurrency = currency.trim().toUpperCase();
        String rawResponse = gateway.executeCharge(amountInCents, normalizedCurrency, customerId.trim());

        String[] parts = rawResponse.split(":", 3);
        if (parts.length == 3 && "APPROVED".equalsIgnoreCase(parts[0])) {
            return new PaymentResult(true, parts[1], parts[2]);
        }
        String failureCode = parts.length > 1 ? parts[1] : "UNKNOWN";
        String failureMessage = parts.length > 2 ? parts[2] : rawResponse;
        return new PaymentResult(false, failureCode, failureMessage);
    }
}
