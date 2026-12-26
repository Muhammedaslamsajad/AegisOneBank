package com.aegisone.corebanking.api.transferfunds.dto;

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
public class TransferFundsResponse {

    private UUID transactionId;
    private String idempotencyKey;
    private UUID sourceAccountId;
    private UUID targetAccountId;
    private BigDecimal amount;
    private String currency;
    private BigDecimal sourceNewBalance;
    private BigDecimal targetNewBalance;
    private TransactionStatus status;
    private Instant timestamp;
}
