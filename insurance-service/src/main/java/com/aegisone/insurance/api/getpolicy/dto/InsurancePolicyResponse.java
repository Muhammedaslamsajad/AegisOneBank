package com.aegisone.insurance.api.getpolicy.dto;

import com.aegisone.insurance.common.entity.InsuranceCategory;
import com.aegisone.insurance.common.entity.PaymentFrequency;
import com.aegisone.insurance.common.entity.PolicyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsurancePolicyResponse {

    private UUID id;
    private String policyNumber;
    private UUID productId;
    private String productName;
    private InsuranceCategory category;
    private UUID accountId;
    private String customerId;
    private PolicyStatus status;
    private BigDecimal coverageAmount;
    private BigDecimal deductibleAmount;
    private BigDecimal calculatedPremium;
    private PaymentFrequency paymentFrequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean autoRenew;
    private String cancellationReason;
    private Instant cancelledAt;
    private Instant createdAt;
    private Instant updatedAt;
}
