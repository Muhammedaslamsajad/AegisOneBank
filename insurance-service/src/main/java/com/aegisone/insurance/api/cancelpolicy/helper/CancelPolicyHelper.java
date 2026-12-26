package com.aegisone.insurance.api.cancelpolicy.helper;

import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyRequest;
import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyResponse;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.exception.InvalidPolicyStatusException;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class CancelPolicyHelper {

    public void validateAndCancel(InsurancePolicy policy, CancelPolicyRequest request) {
        if (policy.getStatus() == PolicyStatus.CANCELLED || policy.getStatus() == PolicyStatus.EXPIRED) {
            throw new InvalidPolicyStatusException(
                    InsuranceConstants.MSG_POLICY_ALREADY_CANCELLED_OR_EXPIRED + policy.getStatus());
        }

        policy.setStatus(PolicyStatus.CANCELLED);
        policy.setAutoRenew(false);
        policy.setCancelledAt(Instant.now());
        if (request != null && request.getReason() != null && !request.getReason().isBlank()) {
            policy.setCancellationReason(request.getReason().trim());
        } else {
            policy.setCancellationReason("Cancelled by customer");
        }
    }

    public CancelPolicyResponse toResponse(InsurancePolicy policy) {
        return CancelPolicyResponse.builder()
                .id(policy.getId())
                .policyNumber(policy.getPolicyNumber())
                .status(policy.getStatus())
                .autoRenew(policy.isAutoRenew())
                .cancellationReason(policy.getCancellationReason())
                .cancelledAt(policy.getCancelledAt())
                .build();
    }
}
