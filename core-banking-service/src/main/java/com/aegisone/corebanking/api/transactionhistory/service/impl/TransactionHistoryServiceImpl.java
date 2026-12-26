package com.aegisone.corebanking.api.transactionhistory.service.impl;

import com.aegisone.corebanking.api.transactionhistory.dto.TransactionHistoryResponse;
import com.aegisone.corebanking.api.transactionhistory.helper.TransactionHistoryHelper;
import com.aegisone.corebanking.api.transactionhistory.service.TransactionHistoryService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.exception.AccountNotFoundException;
import com.aegisone.corebanking.common.repository.AccountRepository;
import com.aegisone.corebanking.common.repository.LedgerEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionHistoryServiceImpl implements TransactionHistoryService {

    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final TransactionHistoryHelper transactionHistoryHelper;

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionHistoryResponse> getTransactionHistory(UUID accountId, Pageable pageable) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(AccountConstants.MSG_ACCOUNT_NOT_FOUND + accountId);
        }
        return ledgerEntryRepository.findByAccountIdOrderByCreatedAtDesc(accountId, pageable)
                .map(transactionHistoryHelper::toResponse);
    }
}
