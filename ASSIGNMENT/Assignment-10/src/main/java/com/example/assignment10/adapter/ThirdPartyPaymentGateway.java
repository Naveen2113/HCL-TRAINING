package com.example.assignment10.adapter;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Simulated external (third-party) payment gateway with an incompatible API.
 *
 * <p>Notice how this class expects:
 * <ul>
 *   <li>Amount in minor units (cents/paise as {@code int}) instead of {@code double}.</li>
 *   <li>A different parameter order and method name ({@code executeCharge}).</li>
 *   <li>Returns a raw colon-delimited status string instead of a {@link PaymentResult}.</li>
 * </ul>
 */
@Component
public class ThirdPartyPaymentGateway {

    public String executeCharge(int amountInCents, String isoCurrencyCode, String payerReference) {
        if (amountInCents <= 0) {
            return "FAILED:INVALID_AMOUNT:Amount must be positive";
        }
        String txnRef = "TPG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "APPROVED:" + txnRef + ":Charged " + amountInCents + " " + isoCurrencyCode
                + " for " + payerReference;
    }
}
