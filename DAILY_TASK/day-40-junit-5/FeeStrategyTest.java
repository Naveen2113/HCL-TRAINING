package com.example.booksapi.service.fee;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("LateFeeStrategy Implementations — Unit Tests")
class FeeStrategyTest {

    @ParameterizedTest(name = "{0}: {1} days => {2}")
    @MethodSource("strategyCases")
    @DisplayName("Each strategy multiplies chargeable days by its documented daily rate")
    void strategies_calculateExpectedBaseFee(LateFeeStrategy strategy, int days, BigDecimal expected) {
        assertEquals(expected, strategy.calculateBaseFee(days));
    }

    @Test
    @DisplayName("Each strategy rejects negative chargeable days")
    void strategies_negativeDays_throwIllegalArgumentException() {
        List<LateFeeStrategy> strategies = List.of(
                new StandardFeeStrategy(),
                new PremiumFeeStrategy(),
                new StudentFeeStrategy()
        );
        assertAll(strategies.stream()
                .map(strategy -> () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> strategy.calculateBaseFee(-1))));
    }

    @Test
    @DisplayName("FeeCalculator rejects empty or null strategy list")
    void feeCalculator_invalidConstructorStrategies_throwsException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new FeeCalculator(List.of())),
                () -> assertThrows(IllegalArgumentException.class, () -> new FeeCalculator(null))
        );
    }

    static Stream<Arguments> strategyCases() {
        return Stream.of(
                Arguments.of(new StandardFeeStrategy(), 0, new BigDecimal("0.00")),
                Arguments.of(new StandardFeeStrategy(), 5, new BigDecimal("50.00")),
                Arguments.of(new PremiumFeeStrategy(), 0, new BigDecimal("0.00")),
                Arguments.of(new PremiumFeeStrategy(), 5, new BigDecimal("25.00")),
                Arguments.of(new StudentFeeStrategy(), 0, new BigDecimal("0.00")),
                Arguments.of(new StudentFeeStrategy(), 5, new BigDecimal("10.00"))
        );
    }
}
