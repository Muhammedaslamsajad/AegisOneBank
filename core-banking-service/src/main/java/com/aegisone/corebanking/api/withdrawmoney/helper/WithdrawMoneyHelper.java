package com.aegisone.corebanking.api.withdrawmoney.helper;

import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyRequest;
import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyResponse;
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
public class WithdrawMoneyHelper {

    public BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    public void validateAccountForWithdrawal(Account account, BigDecimal amount) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountStatusException(AccountConstants.MSG_ACCOUNT_NOT_ACTIVE + account.getStatus());
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(AccountConstants.MSG_INSUFFICIENT_BALANCE + account.getId());
        }
    }

    public Transaction buildTransaction(Account account, WithdrawMoneyRequest request, BigDecimal amount) {
        return Transaction.builder()
                .idempotencyKey(request.getIdempotencyKey())
                .transactionType(TransactionType.WITHDRAWAL)
                .sourceAccountId(account.getId())
                .targetAccountId(AccountConstants.SYSTEM_CASH_ACCOUNT_ID)
                .amount(amount)
                .currency(account.getCurrency())
                .status(TransactionStatus.SUCCESS)
                .description(request.getDescription() != null ? request.getDescription() : "Cash withdrawal")
                .build();
    }

    public List<LedgerEntry> buildLedgerEntries(Transaction transaction, Account account, BigDecimal amount, BigDecimal newBalance) {
        LedgerEntry debitCustomer = LedgerEntry.builder()
                .transactionId(transaction.getId())
                .accountId(account.getId())
                .entryType(LedgerEntryType.DEBIT)
                .amount(amount)
                .balanceAfter(newBalance)
                .currency(account.getCurrency())
                .build();

        LedgerEntry creditVault = LedgerEntry.builder()
                .transactionId(transaction.getId())
                .accountId(AccountConstants.SYSTEM_CASH_ACCOUNT_ID)
                .entryType(LedgerEntryType.CREDIT)
                .amount(amount)
                .balanceAfter(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .currency(account.getCurrency())
                .build();

        return List.of(debitCustomer, creditVault);
    }

    public WithdrawMoneyResponse toResponse(Transaction transaction, Account account) {
        return WithdrawMoneyResponse.builder()
                .transactionId(transaction.getId())
                .accountId(account.getId())
                .idempotencyKey(transaction.getIdempotencyKey())
                .amount(transaction.getAmount())
                .newBalance(account.getBalance())
                .currency(account.getCurrency())
                .status(transaction.getStatus())
                .timestamp(transaction.getCreatedAt() != null ? transaction.getCreatedAt() : Instant.now())
                .build();
    }
}
