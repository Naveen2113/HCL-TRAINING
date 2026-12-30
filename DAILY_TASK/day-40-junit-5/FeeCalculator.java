package com.example.booksapi.service.fee;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Calculates library overdue and lost-book fees using tier-specific {@link LateFeeStrategy} implementations.
 */
@Service
public class FeeCalculator {

    public static final int GRACE_PERIOD_DAYS = 2;
    public static final int MAX_OVERDUE_DAYS = 3650;
    public static final BigDecimal MIN_FEE = new BigDecimal("0.00");
    public static final BigDecimal MAX_LATE_FEE_CAP = new BigDecimal("500.00");
    public static final BigDecimal LOST_BOOK_PROCESSING_FEE = new BigDecimal("25.00");
    public static final BigDecimal MAX_REPLACEMENT_COST = new BigDecimal("50000.00");

    private final Map<MemberTier, LateFeeStrategy> strategies;

    public FeeCalculator() {
        this(List.of(new StandardFeeStrategy(), new PremiumFeeStrategy(), new StudentFeeStrategy()));
    }

    @Autowired
    public FeeCalculator(List<LateFeeStrategy> strategyList) {
        if (strategyList == null || strategyList.isEmpty()) {
            throw new IllegalArgumentException("At least one LateFeeStrategy must be configured.");
        }
        Map<MemberTier, LateFeeStrategy> map = new EnumMap<>(MemberTier.class);
        for (LateFeeStrategy strategy : strategyList) {
            if (strategy == null || strategy.getTier() == null) {
                throw new IllegalArgumentException("Strategy and strategy tier must not be null.");
            }
            map.put(strategy.getTier(), strategy);
        }
        this.strategies = map;
    }

    public BigDecimal calculateLateFee(int overdueDays, MemberTier tier) {
        validateOverdueDays(overdueDays);
        LateFeeStrategy strategy = resolveStrategy(tier);

        if (isWithinGracePeriod(overdueDays)) {
            return MIN_FEE;
        }
        int chargeableDays = overdueDays - GRACE_PERIOD_DAYS;
        BigDecimal baseFee = strategy.calculateBaseFee(chargeableDays).setScale(2, RoundingMode.HALF_UP);
        if (baseFee.compareTo(MIN_FEE) < 0) {
            return MIN_FEE;
        }
        return baseFee.min(MAX_LATE_FEE_CAP).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotalFee(int overdueDays,
                                        MemberTier tier,
                                        boolean bookLost,
                                        BigDecimal replacementCost) {
        BigDecimal lateFee = calculateLateFee(overdueDays, tier);
        if (!bookLost) {
            return lateFee;
        }
        validateReplacementCost(replacementCost);
        return lateFee
                .add(replacementCost.setScale(2, RoundingMode.HALF_UP))
                .add(LOST_BOOK_PROCESSING_FEE)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isWithinGracePeriod(int overdueDays) {
        validateOverdueDays(overdueDays);
        return overdueDays <= GRACE_PERIOD_DAYS;
    }

    public boolean isFeeCapped(int overdueDays, MemberTier tier) {
        validateOverdueDays(overdueDays);
        LateFeeStrategy strategy = resolveStrategy(tier);
        if (overdueDays <= GRACE_PERIOD_DAYS) {
            return false;
        }
        int chargeableDays = overdueDays - GRACE_PERIOD_DAYS;
        BigDecimal uncapped = strategy.calculateBaseFee(chargeableDays);
        return uncapped.compareTo(MAX_LATE_FEE_CAP) > 0;
    }

    private void validateOverdueDays(int overdueDays) {
        if (overdueDays < 0) {
            throw new IllegalArgumentException("Overdue days must not be negative: " + overdueDays);
        }
        if (overdueDays > MAX_OVERDUE_DAYS) {
            throw new IllegalArgumentException(
                    "Overdue days exceeds maximum supported limit (" + MAX_OVERDUE_DAYS + "): " + overdueDays);
        }
    }

    private void validateReplacementCost(BigDecimal replacementCost) {
        if (replacementCost == null) {
            throw new IllegalArgumentException("Replacement cost is required when a book is marked lost.");
        }
        if (replacementCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Replacement cost must not be negative: " + replacementCost);
        }
        if (replacementCost.compareTo(MAX_REPLACEMENT_COST) > 0) {
            throw new IllegalArgumentException(
                    "Replacement cost exceeds maximum allowed value (" + MAX_REPLACEMENT_COST + ").");
        }
    }

    private LateFeeStrategy resolveStrategy(MemberTier tier) {
        if (tier == null) {
            throw new IllegalArgumentException("Member tier must not be null.");
        }
        LateFeeStrategy strategy = strategies.get(tier);
        if (strategy == null) {
            throw new IllegalStateException("No LateFeeStrategy registered for tier: " + tier);
        }
        return strategy;
    }
}
