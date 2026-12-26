package com.aegisone.insurance.api.renewpolicy.helper;

import com.aegisone.insurance.api.renewpolicy.dto.RenewPolicyResponse;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.exception.InvalidPolicyStatusException;
import com.aegisone.insurance.common.util.PremiumCalculator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class RenewPolicyHelper {

    public void validateAndRenew(InsurancePolicy policy, InsuranceProduct product) {
        if (policy.getStatus() == PolicyStatus.CANCELLED) {
            throw new InvalidPolicyStatusException(InsuranceConstants.MSG_POLICY_CANNOT_RENEW_CANCELLED);
        }

        LocalDate baseDate = policy.getEndDate().isAfter(LocalDate.now())
                ? policy.getEndDate()
                : LocalDate.now();
        policy.setEndDate(baseDate.plusMonths(product.getTermMonthsDefault()));
        policy.setStatus(PolicyStatus.ACTIVE);

        BigDecimal recalculatedPremium = PremiumCalculator.calculatePremium(
                product,
                policy.getCoverageAmount(),
                policy.getDeductibleAmount(),
                policy.getPaymentFrequency()
        );
        policy.setCalculatedPremium(recalculatedPremium);
    }

    public RenewPolicyResponse toResponse(InsurancePolicy policy) {
        return RenewPolicyResponse.builder()
                .id(policy.getId())
                .policyNumber(policy.getPolicyNumber())
                .status(policy.getStatus())
                .calculatedPremium(policy.getCalculatedPremium())
                .paymentFrequency(policy.getPaymentFrequency())
                .startDate(policy.getStartDate())
                .endDate(policy.getEndDate())
                .autoRenew(policy.isAutoRenew())
                .build();
    }
}
