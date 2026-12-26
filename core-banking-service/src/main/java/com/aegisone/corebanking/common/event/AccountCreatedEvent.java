package com.aegisone.corebanking.common.event;

import com.aegisone.corebanking.common.entity.AccountStatus;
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
public class AccountCreatedEvent {

    private UUID eventId;
    private AccountEventType eventType;
    private UUID accountId;
    private String accountNumber;
    private String customerId;
    private BigDecimal initialBalance;
    private String currency;
    private AccountStatus status;
    private Instant timestamp;
}
