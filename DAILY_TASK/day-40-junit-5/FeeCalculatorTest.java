package com.example.booksapi.service.fee;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("FeeCalculator — JUnit 5 Unit & Parameterized Tests")
class FeeCalculatorTest {

    private static int executedTests;
    private FeeCalculator calculator;

    @BeforeAll
    static void beforeAllTests() {
        executedTests = 0;
    }

    @AfterAll
    static void afterAllTests() {
        assertTrue(executedTests >= 8, "Expected at least 8 test executions in FeeCalculatorTest");
    }

    @BeforeEach
    void setUp() {
        calculator = new FeeCalculator();
    }

    @AfterEach
    void tearDown() {
        calculator = null;
        executedTests++;
    }

    @Test
    @DisplayName("Normal overdue fee calculation applies grace period and tier daily rate")
    void calculateLateFee_normalCase_returnsExpectedFee() {
        // Arrange
        int overdueDays = 7;
        BigDecimal expectedStandard = new BigDecimal("50.00");
        BigDecimal expectedPremium = new BigDecimal("25.00");
        BigDecimal expectedStudent = new BigDecimal("10.00");

        // Act
        BigDecimal standardFee = calculator.calculateLateFee(overdueDays, MemberTier.STANDARD);
        BigDecimal premiumFee = calculator.calculateLateFee(overdueDays, MemberTier.PREMIUM);
        BigDecimal studentFee = calculator.calculateLateFee(overdueDays, MemberTier.STUDENT);

        // Assert
        assertAll(
                "Tiered late fees after 2-day grace period",
                () -> assertEquals(expectedStandard, standardFee),
                () -> assertEquals(expectedPremium, premiumFee),
                () -> assertEquals(expectedStudent, studentFee)
        );
    }

    @Test
    @DisplayName("Zero overdue days returns zero fee and stays within grace period")
    void calculateLateFee_zeroDays_returnsZeroFee() {
        int overdueDays = 0;
        BigDecimal fee = calculator.calculateLateFee(overdueDays, MemberTier.STANDARD);
        assertAll(
                () -> assertEquals(FeeCalculator.MIN_FEE, fee),
                () -> assertTrue(calculator.isWithinGracePeriod(overdueDays)),
                () -> assertFalse(calculator.isFeeCapped(overdueDays, MemberTier.STANDARD))
        );
    }

    @Test
    @DisplayName("Minimum boundary: day 2 is free, day 3 incurs exactly one day's fee")
    void calculateLateFee_minimumGraceBoundary_transitionsCorrectly() {
        BigDecimal dayTwoFee = calculator.calculateLateFee(FeeCalculator.GRACE_PERIOD_DAYS, MemberTier.STANDARD);
        BigDecimal dayThreeFee = calculator.calculateLateFee(FeeCalculator.GRACE_PERIOD_DAYS + 1, MemberTier.STANDARD);
        assertAll(
                () -> assertEquals(FeeCalculator.MIN_FEE, dayTwoFee),
                () -> assertTrue(calculator.isWithinGracePeriod(FeeCalculator.GRACE_PERIOD_DAYS)),
                () -> assertEquals(StandardFeeStrategy.DAILY_RATE, dayThreeFee),
                () -> assertFalse(calculator.isWithinGracePeriod(FeeCalculator.GRACE_PERIOD_DAYS + 1))
        );
    }

    @Test
    @DisplayName("Maximum boundary: late fee is capped at 500.00 for long overdue periods")
    void calculateLateFee_exceedsMaximumCap_returnsCap() {
        int exactlyAtCapDays = 52;
        int beyondCapDays = 120;
        BigDecimal atCapFee = calculator.calculateLateFee(exactlyAtCapDays, MemberTier.STANDARD);
        BigDecimal beyondCapFee = calculator.calculateLateFee(beyondCapDays, MemberTier.STANDARD);
        assertAll(
                () -> assertEquals(FeeCalculator.MAX_LATE_FEE_CAP, atCapFee),
                () -> assertFalse(calculator.isFeeCapped(exactlyAtCapDays, MemberTier.STANDARD)),
                () -> assertEquals(FeeCalculator.MAX_LATE_FEE_CAP, beyondCapFee),
                () -> assertTrue(calculator.isFeeCapped(beyondCapDays, MemberTier.STANDARD))
        );
    }

    @Test
    @DisplayName("Maximum supported overdue days boundary succeeds while exceeding it throws")
    void calculateLateFee_maxOverdueDaysBoundary_validatesUpperLimit() {
        int maxAllowed = FeeCalculator.MAX_OVERDUE_DAYS;
        BigDecimal maxAllowedFee = calculator.calculateLateFee(maxAllowed, MemberTier.STUDENT);
        assertEquals(FeeCalculator.MAX_LATE_FEE_CAP, maxAllowedFee);
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateLateFee(maxAllowed + 1, MemberTier.STUDENT));
        assertTrue(ex.getMessage().contains("exceeds maximum"));
    }

    @Test
    @DisplayName("Negative overdue days throw IllegalArgumentException")
    void calculateLateFee_negativeDays_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateLateFee(-5, MemberTier.STANDARD));
        assertTrue(ex.getMessage().contains("must not be negative"));
    }

    @Test
    @DisplayName("Null member tier throws IllegalArgumentException")
    void calculateLateFee_nullTier_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateLateFee(5, null));
    }

    @Test
    @DisplayName("Lost book adds replacement cost and processing surcharge on top of capped late fee")
    void calculateTotalFee_lostBook_addsReplacementAndProcessingFee() {
        BigDecimal total = calculator.calculateTotalFee(100, MemberTier.STANDARD, true, new BigDecimal("350.50"));
        assertEquals(new BigDecimal("875.50"), total);
    }

    @Test
    @DisplayName("Invalid lost-book replacement costs (null, negative, excessive) throw IllegalArgumentException")
    void calculateTotalFee_invalidReplacementCost_throwsExceptions() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.calculateTotalFee(5, MemberTier.STANDARD, true, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.calculateTotalFee(5, MemberTier.STANDARD, true, new BigDecimal("-1.00"))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.calculateTotalFee(5, MemberTier.STANDARD, true, new BigDecimal("50001.00")))
        );
    }

    @Test
    @DisplayName("Non-lost book ignores replacement cost and returns only late fee")
    void calculateTotalFee_notLost_returnsLateFeeOnly() {
        assertEquals(new BigDecimal("15.00"), calculator.calculateTotalFee(5, MemberTier.PREMIUM, false, null));
    }

    @ParameterizedTest(name = "[{index}] {0} days for {1} => expected fee {2}")
    @DisplayName("Parameterized CSV test covering grace period, normal, and capped late fees")
    @CsvSource({
            "0, STANDARD, 0.00",
            "1, STANDARD, 0.00",
            "2, STANDARD, 0.00",
            "3, STANDARD, 10.00",
            "5, PREMIUM, 15.00",
            "12, STUDENT, 20.00",
            "52, STANDARD, 500.00",
            "60, STANDARD, 500.00",
            "102, PREMIUM, 500.00",
            "252, STUDENT, 500.00",
            "300, STUDENT, 500.00"
    })
    void calculateLateFee_csvMatrix_matchesExpectedRules(int overdueDays, MemberTier tier, String expected) {
        assertEquals(new BigDecimal(expected), calculator.calculateLateFee(overdueDays, tier));
    }

    @ParameterizedTest(name = "[{index}] lost={2}, days={0}, tier={1}, replacement={3} => {4}")
    @DisplayName("Parameterized MethodSource test for total fee calculations")
    @MethodSource("totalFeeScenarios")
    void calculateTotalFee_methodSourceScenarios(int overdueDays,
                                                 MemberTier tier,
                                                 boolean bookLost,
                                                 BigDecimal replacementCost,
                                                 BigDecimal expectedTotal) {
        assertEquals(expectedTotal, calculator.calculateTotalFee(overdueDays, tier, bookLost, replacementCost));
    }

    static Stream<Arguments> totalFeeScenarios() {
        return Stream.of(
                Arguments.of(0, MemberTier.STUDENT, false, null, new BigDecimal("0.00")),
                Arguments.of(0, MemberTier.STANDARD, true, new BigDecimal("200.00"), new BigDecimal("225.00")),
                Arguments.of(4, MemberTier.STANDARD, true, new BigDecimal("100.00"), new BigDecimal("145.00")),
                Arguments.of(10, MemberTier.PREMIUM, true, new BigDecimal("0.00"), new BigDecimal("65.00"))
        );
    }
}
