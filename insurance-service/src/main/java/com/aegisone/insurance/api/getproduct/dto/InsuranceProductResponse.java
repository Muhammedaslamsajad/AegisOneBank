package com.aegisone.insurance.api.getproduct.dto;

import com.aegisone.insurance.common.entity.InsuranceCategory;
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
public class InsuranceProductResponse {

    private UUID id;
    private String productCode;
    private String name;
    private InsuranceCategory category;
    private String description;
    private BigDecimal minCoverageAmount;
    private BigDecimal maxCoverageAmount;
    private BigDecimal minDeductible;
    private BigDecimal maxDeductible;
    private BigDecimal baseAnnualRate;
    private Integer termMonthsDefault;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
