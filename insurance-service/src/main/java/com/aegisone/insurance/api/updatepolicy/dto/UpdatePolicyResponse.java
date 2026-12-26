package com.aegisone.insurance.api.updatepolicy.dto;

import com.aegisone.insurance.common.entity.PaymentFrequency;
import com.aegisone.insurance.common.entity.PolicyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePolicyResponse {

    private UUID id;
    private String policyNumber;
    private PolicyStatus status;
    private BigDecimal coverageAmount;
    private BigDecimal deductibleAmount;
    private BigDecimal calculatedPremium;
    private PaymentFrequency paymentFrequency;
    private boolean autoRenew;
    private Instant updatedAt;
}
