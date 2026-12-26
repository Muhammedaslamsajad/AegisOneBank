package com.aegisone.corebanking.api.withdrawmoney.dto;

import com.aegisone.corebanking.common.entity.TransactionStatus;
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
public class WithdrawMoneyResponse {

    private UUID transactionId;
    private UUID accountId;
    private String idempotencyKey;
    private BigDecimal amount;
    private BigDecimal newBalance;
    private String currency;
    private TransactionStatus status;
    private Instant timestamp;
}
