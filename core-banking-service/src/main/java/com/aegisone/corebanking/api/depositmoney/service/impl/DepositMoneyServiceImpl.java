package com.aegisone.corebanking.api.depositmoney.service.impl;

import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyRequest;
import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyResponse;
import com.aegisone.corebanking.api.depositmoney.helper.DepositMoneyHelper;
import com.aegisone.corebanking.api.depositmoney.service.DepositMoneyService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.Transaction;
import com.aegisone.corebanking.common.event.AccountEventProducer;
import com.aegisone.corebanking.common.exception.AccountNotFoundException;
import com.aegisone.corebanking.common.exception.DuplicateTransactionException;
import com.aegisone.corebanking.common.repository.AccountRepository;
import com.aegisone.corebanking.common.repository.LedgerEntryRepository;
import com.aegisone.corebanking.common.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepositMoneyServiceImpl implements DepositMoneyService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final DepositMoneyHelper depositMoneyHelper;
    private final AccountEventProducer accountEventProducer;

    @Override
    @Transactional
    public DepositMoneyResponse depositMoney(UUID accountId, DepositMoneyRequest request) {
        BigDecimal amount = depositMoneyHelper.normalizeAmount(request.getAmount());

        if (transactionRepository.existsByIdempotencyKey(request.getIdempotencyKey())) {
            throw new DuplicateTransactionException(AccountConstants.MSG_DUPLICATE_TRANSACTION + request.getIdempotencyKey());
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(AccountConstants.MSG_ACCOUNT_NOT_FOUND + accountId));

        depositMoneyHelper.validateActiveAccount(account);

        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        Account savedAccount = accountRepository.save(account);

        Transaction savedTransaction = transactionRepository.save(
                depositMoneyHelper.buildTransaction(savedAccount, request, amount)
        );
        ledgerEntryRepository.saveAll(
                depositMoneyHelper.buildLedgerEntries(savedTransaction, savedAccount, amount, newBalance)
        );

        accountEventProducer.publishMoneyDepositedEvent(
                depositMoneyHelper.toEvent(savedTransaction, savedAccount, amount, newBalance)
        );

        return depositMoneyHelper.toResponse(savedTransaction, savedAccount);
    }
}
