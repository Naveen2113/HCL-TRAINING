package com.example.booksapi.service.fee;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class StandardFeeStrategy implements LateFeeStrategy {

    public static final BigDecimal DAILY_RATE = new BigDecimal("10.00");

    @Override
    public MemberTier getTier() {
        return MemberTier.STANDARD;
    }

    @Override
    public BigDecimal getDailyRate() {
        return DAILY_RATE;
    }

    @Override
    public BigDecimal calculateBaseFee(int chargeableDays) {
        if (chargeableDays < 0) {
            throw new IllegalArgumentException("Chargeable days must not be negative.");
        }
        return DAILY_RATE.multiply(BigDecimal.valueOf(chargeableDays))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
