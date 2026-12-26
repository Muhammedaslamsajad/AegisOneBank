package com.aegisone.corebanking.api.transactionhistory.helper;

import com.aegisone.corebanking.api.transactionhistory.dto.TransactionHistoryResponse;
import com.aegisone.corebanking.common.entity.LedgerEntry;
import org.springframework.stereotype.Component;

@Component
public class TransactionHistoryHelper {

    public TransactionHistoryResponse toResponse(LedgerEntry entry) {
        return TransactionHistoryResponse.builder()
                .ledgerEntryId(entry.getId())
                .transactionId(entry.getTransactionId())
                .accountId(entry.getAccountId())
                .entryType(entry.getEntryType())
                .amount(entry.getAmount())
                .balanceAfter(entry.getBalanceAfter())
                .currency(entry.getCurrency())
                .createdAt(entry.getCreatedAt())
                .build();
    }
}
