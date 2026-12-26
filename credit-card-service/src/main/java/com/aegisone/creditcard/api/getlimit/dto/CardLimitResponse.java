package com.aegisone.creditcard.api.getlimit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardLimitResponse {

    private UUID cardId;
    private BigDecimal creditLimit;
    private BigDecimal availableLimit;
    private BigDecimal outstandingBalance;
    private BigDecimal dailySpendingLimit;
    private BigDecimal creditUtilizationPercent;
}
