package com.aegisone.creditcard.api.getcard.dto;

import com.aegisone.creditcard.common.entity.CardNetwork;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CardType;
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
public class CreditCardResponse {

    private UUID id;
    private String maskedCardNumber;
    private String lastFourDigits;
    private UUID cardToken;
    private Integer expiryMonth;
    private Integer expiryYear;
    private CardNetwork cardNetwork;
    private CardType cardType;
    private UUID accountId;
    private String customerId;
    private CardStatus status;
    private BigDecimal creditLimit;
    private BigDecimal availableLimit;
    private BigDecimal outstandingBalance;
    private BigDecimal dailySpendingLimit;
    private BigDecimal creditUtilizationPercent;
    private boolean internationalUsageEnabled;
    private boolean contactlessEnabled;
    private Instant createdAt;
    private Instant updatedAt;
}
