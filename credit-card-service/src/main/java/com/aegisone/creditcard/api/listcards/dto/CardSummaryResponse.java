package com.aegisone.creditcard.api.listcards.dto;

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
public class CardSummaryResponse {

    private UUID id;
    private String maskedCardNumber;
    private String lastFourDigits;
    private UUID cardToken;
    private CardNetwork cardNetwork;
    private CardType cardType;
    private UUID accountId;
    private String customerId;
    private CardStatus status;
    private BigDecimal creditLimit;
    private BigDecimal availableLimit;
    private BigDecimal outstandingBalance;
    private BigDecimal creditUtilizationPercent;
    private Instant createdAt;
}
