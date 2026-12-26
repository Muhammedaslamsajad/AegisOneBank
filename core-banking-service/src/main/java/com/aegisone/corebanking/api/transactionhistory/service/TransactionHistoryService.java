package com.aegisone.corebanking.api.transactionhistory.service;

import com.aegisone.corebanking.api.transactionhistory.dto.TransactionHistoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TransactionHistoryService {

    Page<TransactionHistoryResponse> getTransactionHistory(UUID accountId, Pageable pageable);
}
