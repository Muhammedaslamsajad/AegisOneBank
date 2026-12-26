package com.aegisone.insurance.api.getpolicy.helper;

import com.aegisone.insurance.api.getpolicy.dto.InsurancePolicyResponse;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import org.springframework.stereotype.Component;

@Component
public class GetPolicyHelper {

    public InsurancePolicyResponse toResponse(InsurancePolicy policy) {
        return InsurancePolicyResponse.builder()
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
                .cancellationReason(policy.getCancellationReason())
                .cancelledAt(policy.getCancelledAt())
                .createdAt(policy.getCreatedAt())
                .updatedAt(policy.getUpdatedAt())
                .build();
    }
}
