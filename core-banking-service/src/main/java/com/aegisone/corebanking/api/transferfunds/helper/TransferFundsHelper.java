package com.aegisone.corebanking.api.transferfunds.helper;

import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsRequest;
import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsResponse;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.entity.LedgerEntry;
import com.aegisone.corebanking.common.entity.LedgerEntryType;
import com.aegisone.corebanking.common.entity.Transaction;
import com.aegisone.corebanking.common.entity.TransactionStatus;
import com.aegisone.corebanking.common.entity.TransactionType;
import com.aegisone.corebanking.common.exception.InsufficientBalanceException;
import com.aegisone.corebanking.common.exception.InvalidAccountStatusException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Component
public class TransferFundsHelper {

    public BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    public void validateTransferRequest(TransferFundsRequest request) {
        if (request.getSourceAccountId().equals(request.getTargetAccountId())) {
            throw new IllegalArgumentException(AccountConstants.MSG_SAME_ACCOUNT_TRANSFER);
        }
    }

    public void validateAccountsForTransfer(Account source, Account target, BigDecimal amount) {
        if (source.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountStatusException(AccountConstants.MSG_ACCOUNT_NOT_ACTIVE + source.getStatus());
        }
        if (target.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountStatusException(AccountConstants.MSG_ACCOUNT_NOT_ACTIVE + target.getStatus());
        }
        if (!source.getCurrency().equalsIgnoreCase(target.getCurrency())) {
            throw new IllegalArgumentException(AccountConstants.MSG_CURRENCY_MISMATCH);
        }
        if (source.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(AccountConstants.MSG_INSUFFICIENT_BALANCE + source.getId());
        }
    }

    public Transaction buildTransaction(Account source, Account target, TransferFundsRequest request, BigDecimal amount) {
        return Transaction.builder()
                .idempotencyKey(request.getIdempotencyKey())
                .transactionType(TransactionType.TRANSFER)
                .sourceAccountId(source.getId())
                .targetAccountId(target.getId())
                .amount(amount)
                .currency(source.getCurrency())
                .status(TransactionStatus.SUCCESS)
                .description(request.getDescription() != null ? request.getDescription() : "Internal fund transfer")
                .build();
    }

    public List<LedgerEntry> buildLedgerEntries(
            Transaction transaction,
            Account source,
            Account target,
            BigDecimal amount,
            BigDecimal sourceNewBalance,
            BigDecimal targetNewBalance) {

        LedgerEntry debitSource = LedgerEntry.builder()
                .transactionId(transaction.getId())
                .accountId(source.getId())
                .entryType(LedgerEntryType.DEBIT)
                .amount(amount)
                .balanceAfter(sourceNewBalance)
                .currency(source.getCurrency())
                .build();

        LedgerEntry creditTarget = LedgerEntry.builder()
                .transactionId(transaction.getId())
                .accountId(target.getId())
                .entryType(LedgerEntryType.CREDIT)
                .amount(amount)
                .balanceAfter(targetNewBalance)
                .currency(target.getCurrency())
                .build();

        return List.of(debitSource, creditTarget);
    }

    public TransferFundsResponse toResponse(Transaction transaction, Account source, Account target) {
        return TransferFundsResponse.builder()
                .transactionId(transaction.getId())
                .idempotencyKey(transaction.getIdempotencyKey())
                .sourceAccountId(source.getId())
                .targetAccountId(target.getId())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .sourceNewBalance(source.getBalance())
                .targetNewBalance(target.getBalance())
                .status(transaction.getStatus())
                .timestamp(transaction.getCreatedAt() != null ? transaction.getCreatedAt() : Instant.now())
                .build();
    }
}
