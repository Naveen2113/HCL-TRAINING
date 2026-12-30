package com.example.assignment10.adapter;

/**
 * Value object representing the outcome of a payment processed through {@link PaymentProcessor}.
 */
public record PaymentResult(boolean success, String transactionId, String message) {
}
