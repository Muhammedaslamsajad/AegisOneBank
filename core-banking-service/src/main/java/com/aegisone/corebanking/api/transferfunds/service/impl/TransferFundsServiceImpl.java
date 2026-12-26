package com.aegisone.corebanking.api.transferfunds.service.impl;

import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsRequest;
import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsResponse;
import com.aegisone.corebanking.api.transferfunds.helper.TransferFundsHelper;
import com.aegisone.corebanking.api.transferfunds.service.TransferFundsService;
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

@Service
@RequiredArgsConstructor
public class TransferFundsServiceImpl implements TransferFundsService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final TransferFundsHelper transferFundsHelper;

    @Override
    @Transactional
    public TransferFundsResponse transferFunds(TransferFundsRequest request) {
        transferFundsHelper.validateTransferRequest(request);
        BigDecimal amount = transferFundsHelper.normalizeAmount(request.getAmount());

        if (transactionRepository.existsByIdempotencyKey(request.getIdempotencyKey())) {
            throw new DuplicateTransactionException(AccountConstants.MSG_DUPLICATE_TRANSACTION + request.getIdempotencyKey());
        }

        Account sourceAccount = accountRepository.findById(request.getSourceAccountId())
                .orElseThrow(() -> new AccountNotFoundException(
                        AccountConstants.MSG_ACCOUNT_NOT_FOUND + request.getSourceAccountId()));

        Account targetAccount = accountRepository.findById(request.getTargetAccountId())
                .orElseThrow(() -> new AccountNotFoundException(
                        AccountConstants.MSG_ACCOUNT_NOT_FOUND + request.getTargetAccountId()));

        transferFundsHelper.validateAccountsForTransfer(sourceAccount, targetAccount, amount);

        BigDecimal sourceNewBalance = sourceAccount.getBalance().subtract(amount);
        BigDecimal targetNewBalance = targetAccount.getBalance().add(amount);

        sourceAccount.setBalance(sourceNewBalance);
        targetAccount.setBalance(targetNewBalance);

        Account savedSource = accountRepository.save(sourceAccount);
        Account savedTarget = accountRepository.save(targetAccount);

        Transaction savedTransaction = transactionRepository.save(
                transferFundsHelper.buildTransaction(savedSource, savedTarget, request, amount)
        );

        ledgerEntryRepository.saveAll(
                transferFundsHelper.buildLedgerEntries(
                        savedTransaction, savedSource, savedTarget, amount, sourceNewBalance, targetNewBalance
                )
        );

        return transferFundsHelper.toResponse(savedTransaction, savedSource, savedTarget);
    }
}
