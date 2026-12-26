package com.aegisone.corebanking.api.transactionhistory.dto;

import com.aegisone.corebanking.common.entity.LedgerEntryType;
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
public class TransactionHistoryResponse {

    private UUID ledgerEntryId;
    private UUID transactionId;
    private UUID accountId;
    private LedgerEntryType entryType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String currency;
    private Instant createdAt;
}
