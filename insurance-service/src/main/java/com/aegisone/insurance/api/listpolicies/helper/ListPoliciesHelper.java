package com.aegisone.insurance.api.listpolicies.helper;

import com.aegisone.insurance.api.listpolicies.dto.PolicySummaryResponse;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ListPoliciesHelper {

    public List<PolicySummaryResponse> toResponseList(List<InsurancePolicy> policies) {
        return policies.stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    private PolicySummaryResponse toSummaryResponse(InsurancePolicy policy) {
        return PolicySummaryResponse.builder()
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
                .build();
    }
}
