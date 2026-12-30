package com.example.assignment10.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DiscountStrategyTest {

    private NoDiscountStrategy noDiscount;
    private PercentageDiscountStrategy tenPercentDiscount;
    private FixedDiscountStrategy fixedDiscount;
    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        noDiscount = new NoDiscountStrategy();
        tenPercentDiscount = new PercentageDiscountStrategy(10.0);
        fixedDiscount = new FixedDiscountStrategy(150.0);
        discountService = new DiscountService(noDiscount);
    }

    @Test
    void noDiscountStrategy_returnsZero() {
        assertEquals(0.0, noDiscount.calculateDiscount(1000.0));
        assertEquals(1000.0, discountService.calculateFinalAmount(1000.0));
    }

    @Test
    void percentageDiscountStrategy_calculatesExpectedDiscount() {
        assertEquals(100.0, discountService.calculateDiscount(1000.0, tenPercentDiscount), 0.001);
        assertEquals(900.0, discountService.calculateFinalAmount(1000.0, tenPercentDiscount), 0.001);
    }

    @Test
    void fixedDiscountStrategy_appliesFixedAmountOrCapsAtOriginalAmount() {
        assertEquals(150.0, discountService.calculateDiscount(1000.0, fixedDiscount), 0.001);
        assertEquals(850.0, discountService.calculateFinalAmount(1000.0, fixedDiscount), 0.001);

        // When amount is less than fixed discount, discount is capped at amount
        assertEquals(100.0, discountService.calculateDiscount(100.0, fixedDiscount), 0.001);
        assertEquals(0.0, discountService.calculateFinalAmount(100.0, fixedDiscount), 0.001);
    }

    @Test
    void discountService_supportsInterchangeableStrategies() {
        double fee = 2000.0;
        assertEquals(2000.0, discountService.calculateFinalAmount(fee, noDiscount), 0.001);
        assertEquals(1800.0, discountService.calculateFinalAmount(fee, tenPercentDiscount), 0.001);
        assertEquals(1850.0, discountService.calculateFinalAmount(fee, fixedDiscount), 0.001);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-1.0, 101.0})
    void percentageDiscountStrategy_invalidPercentage_throwsException(double percentage) {
        assertThrows(IllegalArgumentException.class, () -> new PercentageDiscountStrategy(percentage));
    }

    @Test
    void negativeInputsAndNullStrategy_throwException() {
        assertThrows(IllegalArgumentException.class, () -> noDiscount.calculateDiscount(-10.0));
        assertThrows(IllegalArgumentException.class, () -> tenPercentDiscount.calculateDiscount(-10.0));
        assertThrows(IllegalArgumentException.class, () -> fixedDiscount.calculateDiscount(-10.0));
        assertThrows(IllegalArgumentException.class, () -> new FixedDiscountStrategy(-5.0));
        assertThrows(IllegalArgumentException.class, () -> discountService.calculateDiscount(100.0, null));
        assertThrows(IllegalArgumentException.class, () -> new DiscountService(null));
    }
}
