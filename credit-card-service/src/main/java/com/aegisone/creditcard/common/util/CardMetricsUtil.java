package com.aegisone.creditcard.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CardMetricsUtil {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private CardMetricsUtil() {
    }

    public static BigDecimal calculateUtilizationPercent(BigDecimal outstandingBalance, BigDecimal creditLimit) {
        if (creditLimit == null || creditLimit.compareTo(BigDecimal.ZERO) <= 0 || outstandingBalance == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return outstandingBalance
                .multiply(ONE_HUNDRED)
                .divide(creditLimit, 2, RoundingMode.HALF_UP);
    }
}
