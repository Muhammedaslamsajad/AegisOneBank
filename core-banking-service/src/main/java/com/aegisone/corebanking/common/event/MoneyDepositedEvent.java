package com.aegisone.corebanking.common.event;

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
public class MoneyDepositedEvent {

    private UUID eventId;
    private AccountEventType eventType;
    private UUID accountId;
    private UUID transactionId;
    private BigDecimal amount;
    private BigDecimal newBalance;
    private String currency;
    private Instant timestamp;
}
