package com.aegisone.insurance.api.renewpolicy.dto;

import com.aegisone.insurance.common.entity.PaymentFrequency;
import com.aegisone.insurance.common.entity.PolicyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RenewPolicyResponse {

    private UUID id;
    private String policyNumber;
    private PolicyStatus status;
    private BigDecimal calculatedPremium;
    private PaymentFrequency paymentFrequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean autoRenew;
}
