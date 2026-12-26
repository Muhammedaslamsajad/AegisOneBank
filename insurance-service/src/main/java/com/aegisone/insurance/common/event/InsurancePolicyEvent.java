package com.aegisone.insurance.common.event;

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
public class InsurancePolicyEvent {

    private UUID eventId;
    private InsuranceEventType eventType;
    private UUID policyId;
    private String policyNumber;
    private UUID productId;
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
    private Instant timestamp;
}
