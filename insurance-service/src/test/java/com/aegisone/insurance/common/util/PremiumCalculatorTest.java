package com.aegisone.insurance.common.util;

import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.entity.PaymentFrequency;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PremiumCalculatorTest {

    @Test
    void calculatePremium_AppliesDeductibleDiscountAndFrequencyDivisor() {
        InsuranceProduct product = InsuranceProduct.builder()
                .minCoverageAmount(new BigDecimal("10000.00"))
                .maxCoverageAmount(new BigDecimal("500000.00"))
                .minDeductible(new BigDecimal("250.00"))
                .maxDeductible(new BigDecimal("10000.00"))
                .baseAnnualRate(new BigDecimal("0.0400"))
                .build();

        // baseAnnual = 100000 * 0.04 = 4000.00; discount = 1000 * 0.15 = 150.00 -> adjustedAnnual = 3850.00
        BigDecimal annual = PremiumCalculator.calculatePremium(
                product, new BigDecimal("100000.00"), new BigDecimal("1000.00"), PaymentFrequency.ANNUAL);
        BigDecimal quarterly = PremiumCalculator.calculatePremium(
                product, new BigDecimal("100000.00"), new BigDecimal("1000.00"), PaymentFrequency.QUARTERLY);
        BigDecimal monthly = PremiumCalculator.calculatePremium(
                product, new BigDecimal("100000.00"), new BigDecimal("1000.00"), PaymentFrequency.MONTHLY);

        assertEquals(new BigDecimal("3850.00"), annual);
        assertEquals(new BigDecimal("962.50"), quarterly);
        assertEquals(new BigDecimal("320.83"), monthly);
    }
}
