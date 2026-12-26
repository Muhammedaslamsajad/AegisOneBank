package com.aegisone.insurance.common.util;

import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.entity.PaymentFrequency;
import com.aegisone.insurance.common.exception.InvalidCoverageException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PremiumCalculator {

    private static final BigDecimal DEDUCTIBLE_DISCOUNT_FACTOR = new BigDecimal("0.15");
    private static final BigDecimal MINIMUM_ANNUAL_RATIO = new BigDecimal("0.50");
    private static final BigDecimal MINIMUM_PREMIUM = new BigDecimal("1.00");

    private PremiumCalculator() {
    }

    public static void validateBounds(InsuranceProduct product, BigDecimal coverageAmount, BigDecimal deductibleAmount) {
        if (coverageAmount.compareTo(product.getMinCoverageAmount()) < 0
                || coverageAmount.compareTo(product.getMaxCoverageAmount()) > 0) {
            throw new InvalidCoverageException(
                    "coverageAmount must be between " + product.getMinCoverageAmount()
                            + " and " + product.getMaxCoverageAmount()
            );
        }
        if (deductibleAmount.compareTo(product.getMinDeductible()) < 0
                || deductibleAmount.compareTo(product.getMaxDeductible()) > 0) {
            throw new InvalidCoverageException(
                    "deductibleAmount must be between " + product.getMinDeductible()
                            + " and " + product.getMaxDeductible()
            );
        }
    }

    public static BigDecimal calculatePremium(
            InsuranceProduct product,
            BigDecimal coverageAmount,
            BigDecimal deductibleAmount,
            PaymentFrequency frequency) {

        BigDecimal baseAnnual = coverageAmount.multiply(product.getBaseAnnualRate());
        BigDecimal discount = deductibleAmount.multiply(DEDUCTIBLE_DISCOUNT_FACTOR);
        BigDecimal minimumAnnual = baseAnnual.multiply(MINIMUM_ANNUAL_RATIO);
        BigDecimal adjustedAnnual = baseAnnual.subtract(discount).max(minimumAnnual);

        BigDecimal divisor = switch (frequency) {
            case MONTHLY -> BigDecimal.valueOf(12);
            case QUARTERLY -> BigDecimal.valueOf(4);
            case ANNUAL -> BigDecimal.ONE;
        };

        BigDecimal premium = adjustedAnnual.divide(divisor, 2, RoundingMode.HALF_UP);
        return premium.max(MINIMUM_PREMIUM).setScale(2, RoundingMode.HALF_UP);
    }
}
