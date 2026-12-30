package com.example.assignment10.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentGatewayAdapterTest {

    @Mock
    private ThirdPartyPaymentGateway gateway;

    @Mock
    private PaymentProcessor paymentProcessor;

    private PaymentGatewayAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new PaymentGatewayAdapter(gateway);
    }

    @Test
    void processPayment_approvedResponse_convertsUnitsAndReturnsSuccessResult() {
        when(gateway.executeCharge(4999, "USD", "STU-101"))
                .thenReturn("APPROVED:TPG-12345678:Charged 4999 USD for STU-101");

        PaymentResult result = adapter.processPayment(" STU-101 ", 49.99, " usd ");

        assertTrue(result.success());
        assertEquals("TPG-12345678", result.transactionId());
        assertEquals("Charged 4999 USD for STU-101", result.message());
        verify(gateway).executeCharge(4999, "USD", "STU-101");
    }

    @Test
    void processPayment_failedResponse_returnsFailureResult() {
        when(gateway.executeCharge(1000, "INR", "STU-102"))
                .thenReturn("FAILED:DECLINED:Insufficient balance");

        PaymentResult result = adapter.processPayment("STU-102", 10.0, "INR");

        assertFalse(result.success());
        assertEquals("DECLINED", result.transactionId());
        assertEquals("Insufficient balance", result.message());
    }

    @Test
    void processPayment_invalidArguments_throwWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class, () -> adapter.processPayment("", 10.0, "USD"));
        assertThrows(IllegalArgumentException.class, () -> adapter.processPayment("STU-1", 0.0, "USD"));
        assertThrows(IllegalArgumentException.class, () -> adapter.processPayment("STU-1", -5.0, "USD"));
        assertThrows(IllegalArgumentException.class, () -> adapter.processPayment("STU-1", 10.0, " "));
        verifyNoInteractions(gateway);
    }

    @Test
    void processPayment_withRealSimulatedGateway_succeeds() {
        PaymentGatewayAdapter realAdapter = new PaymentGatewayAdapter(new ThirdPartyPaymentGateway());
        CheckoutService checkoutService = new CheckoutService(realAdapter);

        PaymentResult result = checkoutService.checkout("STU-200", 25.50, "inr");

        assertTrue(result.success());
        assertTrue(result.transactionId().startsWith("TPG-"));
    }

    @Test
    void checkoutService_delegatesOnlyToPaymentProcessor() {
        CheckoutService checkoutService = new CheckoutService(paymentProcessor);
        PaymentResult expected = new PaymentResult(true, "TXN-1", "OK");
        when(paymentProcessor.processPayment("STU-9", 100.0, "USD")).thenReturn(expected);

        PaymentResult actual = checkoutService.checkout("STU-9", 100.0, "USD");

        assertEquals(expected, actual);
        verify(paymentProcessor).processPayment("STU-9", 100.0, "USD");
    }
}
