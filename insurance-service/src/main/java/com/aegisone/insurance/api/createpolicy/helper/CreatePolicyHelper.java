package com.aegisone.insurance.api.createpolicy.helper;

import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyRequest;
import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyResponse;
import com.aegisone.insurance.common.client.CoreBankingAccountResponse;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.exception.AccountValidationException;
import com.aegisone.insurance.common.exception.InvalidCoverageException;
import com.aegisone.insurance.common.util.PremiumCalculator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDate;

@Component
public class CreatePolicyHelper {

    private static final SecureRandom RANDOM = new SecureRandom();

    public void validateLinkedAccount(CoreBankingAccountResponse account, String requestedCustomerId) {
        if (!InsuranceConstants.ACTIVE_ACCOUNT_STATUS.equalsIgnoreCase(account.getStatus())) {
            throw new AccountValidationException(
                    "Linked bank account is not ACTIVE. Current status: " + account.getStatus());
        }
        if (!requestedCustomerId.equals(account.getCustomerId())) {
            throw new AccountValidationException(
                    "Linked bank account does not belong to customerId: " + requestedCustomerId);
        }
    }

    public void validateProductActive(InsuranceProduct product) {
        if (!product.isActive()) {
            throw new InvalidCoverageException(InsuranceConstants.MSG_PRODUCT_INACTIVE + product.getProductCode());
        }
    }

    public String generatePolicyNumber() {
        long num = 1000000000L + (Math.abs(RANDOM.nextLong()) % 9000000000L);
        return InsuranceConstants.POLICY_NUMBER_PREFIX + num;
    }

    public InsurancePolicy toEntity(CreatePolicyRequest request, InsuranceProduct product, String policyNumber) {
        BigDecimal coverage = request.getCoverageAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal deductible = request.getDeductibleAmount().setScale(2, RoundingMode.HALF_UP);
        PremiumCalculator.validateBounds(product, coverage, deductible);

        BigDecimal premium = PremiumCalculator.calculatePremium(
                product, coverage, deductible, request.getPaymentFrequency());

        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();
        LocalDate endDate = startDate.plusMonths(product.getTermMonthsDefault());

        return InsurancePolicy.builder()
                .policyNumber(policyNumber)
                .productId(product.getId())
                .productName(product.getName())
                .category(product.getCategory())
                .accountId(request.getAccountId())
                .customerId(request.getCustomerId())
                .status(PolicyStatus.ACTIVE)
                .coverageAmount(coverage)
                .deductibleAmount(deductible)
                .calculatedPremium(premium)
                .paymentFrequency(request.getPaymentFrequency())
                .startDate(startDate)
                .endDate(endDate)
                .autoRenew(request.getAutoRenew() == null || request.getAutoRenew())
                .build();
    }

    public CreatePolicyResponse toResponse(InsurancePolicy policy) {
        return CreatePolicyResponse.builder()
                .id(policy.getId())
                .policyNumber(policy.getPolicyNumber())
                .productId(policy.getProductId())
                .productName(policy.getProductName())
                .category(policy.getCategory())
                .accountId(policy.getAccountId())
                .customerId(policy.getCustomerId())
                .status(policy.getStatus())
                .coverageAmount(policy.getCoverageAmount())
                .deductibleAmount(policy.getDeductibleAmount())
                .calculatedPremium(policy.getCalculatedPremium())
                .paymentFrequency(policy.getPaymentFrequency())
                .startDate(policy.getStartDate())
                .endDate(policy.getEndDate())
                .autoRenew(policy.isAutoRenew())
                .createdAt(policy.getCreatedAt())
                .build();
    }
}
