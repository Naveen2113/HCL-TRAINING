package com.example.booksapi.service.fee;

import java.math.BigDecimal;

public interface LateFeeStrategy {
    MemberTier getTier();

    BigDecimal getDailyRate();

    BigDecimal calculateBaseFee(int chargeableDays);
}
