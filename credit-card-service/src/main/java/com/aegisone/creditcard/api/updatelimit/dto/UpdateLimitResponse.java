package com.aegisone.creditcard.api.updatelimit.dto;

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
public class UpdateLimitResponse {

    private UUID cardId;
    private BigDecimal creditLimit;
    private BigDecimal availableLimit;
    private BigDecimal outstandingBalance;
    private BigDecimal dailySpendingLimit;
    private BigDecimal creditUtilizationPercent;
    private Instant updatedAt;
}
