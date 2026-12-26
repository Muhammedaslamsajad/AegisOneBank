package com.aegisone.corebanking.api.withdrawmoney.service.impl;

import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyRequest;
import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyResponse;
import com.aegisone.corebanking.api.withdrawmoney.helper.WithdrawMoneyHelper;
import com.aegisone.corebanking.api.withdrawmoney.service.WithdrawMoneyService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.Transaction;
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
public class WithdrawMoneyServiceImpl implements WithdrawMoneyService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final WithdrawMoneyHelper withdrawMoneyHelper;

    @Override
    @Transactional
    public WithdrawMoneyResponse withdrawMoney(UUID accountId, WithdrawMoneyRequest request) {
        BigDecimal amount = withdrawMoneyHelper.normalizeAmount(request.getAmount());

        if (transactionRepository.existsByIdempotencyKey(request.getIdempotencyKey())) {
            throw new DuplicateTransactionException(AccountConstants.MSG_DUPLICATE_TRANSACTION + request.getIdempotencyKey());
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(AccountConstants.MSG_ACCOUNT_NOT_FOUND + accountId));

        withdrawMoneyHelper.validateAccountForWithdrawal(account, amount);

        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        Account savedAccount = accountRepository.save(account);

        Transaction savedTransaction = transactionRepository.save(
                withdrawMoneyHelper.buildTransaction(savedAccount, request, amount)
        );
        ledgerEntryRepository.saveAll(
                withdrawMoneyHelper.buildLedgerEntries(savedTransaction, savedAccount, amount, newBalance)
        );

        return withdrawMoneyHelper.toResponse(savedTransaction, savedAccount);
    }
}
