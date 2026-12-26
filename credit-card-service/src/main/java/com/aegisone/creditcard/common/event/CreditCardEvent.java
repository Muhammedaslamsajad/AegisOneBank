package com.aegisone.creditcard.common.event;

import com.aegisone.creditcard.common.entity.CardStatus;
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
public class CreditCardEvent {

    private UUID eventId;
    private CreditCardEventType eventType;
    private UUID cardId;
    private UUID cardToken;
    private String maskedCardNumber;
    private UUID accountId;
    private String customerId;
    private CardStatus status;
    private BigDecimal creditLimit;
    private BigDecimal availableLimit;
    private BigDecimal dailySpendingLimit;
    private Instant timestamp;
}
