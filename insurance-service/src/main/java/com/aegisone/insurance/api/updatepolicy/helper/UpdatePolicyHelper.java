package com.aegisone.insurance.api.updatepolicy.helper;

import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyRequest;
import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyResponse;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.entity.PaymentFrequency;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.exception.InvalidCoverageException;
import com.aegisone.insurance.common.exception.InvalidPolicyStatusException;
import com.aegisone.insurance.common.util.PremiumCalculator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class UpdatePolicyHelper {

    public void validateAndApplyUpdates(InsurancePolicy policy, InsuranceProduct product, UpdatePolicyRequest request) {
        if (policy.getStatus() != PolicyStatus.ACTIVE) {
            throw new InvalidPolicyStatusException(InsuranceConstants.MSG_POLICY_NOT_ACTIVE + policy.getStatus());
        }
        if (request.getCoverageAmount() == null
                && request.getDeductibleAmount() == null
                && request.getPaymentFrequency() == null
                && request.getAutoRenew() == null) {
            throw new InvalidCoverageException("At least one updatable field must be provided.");
        }

        BigDecimal newCoverage = request.getCoverageAmount() != null
                ? request.getCoverageAmount().setScale(2, RoundingMode.HALF_UP)
                : policy.getCoverageAmount();

        BigDecimal newDeductible = request.getDeductibleAmount() != null
                ? request.getDeductibleAmount().setScale(2, RoundingMode.HALF_UP)
                : policy.getDeductibleAmount();

        PaymentFrequency newFrequency = request.getPaymentFrequency() != null
                ? request.getPaymentFrequency()
                : policy.getPaymentFrequency();

        PremiumCalculator.validateBounds(product, newCoverage, newDeductible);
        BigDecimal recalculatedPremium = PremiumCalculator.calculatePremium(
                product, newCoverage, newDeductible, newFrequency);

        policy.setCoverageAmount(newCoverage);
        policy.setDeductibleAmount(newDeductible);
        policy.setPaymentFrequency(newFrequency);
        policy.setCalculatedPremium(recalculatedPremium);

        if (request.getAutoRenew() != null) {
            policy.setAutoRenew(request.getAutoRenew());
        }
    }

    public UpdatePolicyResponse toResponse(InsurancePolicy policy) {
        return UpdatePolicyResponse.builder()
                .id(policy.getId())
                .policyNumber(policy.getPolicyNumber())
                .status(policy.getStatus())
                .coverageAmount(policy.getCoverageAmount())
                .deductibleAmount(policy.getDeductibleAmount())
                .calculatedPremium(policy.getCalculatedPremium())
                .paymentFrequency(policy.getPaymentFrequency())
                .autoRenew(policy.isAutoRenew())
                .updatedAt(policy.getUpdatedAt())
                .build();
    }
}
