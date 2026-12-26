package com.aegisone.corebanking.api.depositmoney.helper;

import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyRequest;
import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyResponse;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.entity.LedgerEntry;
import com.aegisone.corebanking.common.entity.LedgerEntryType;
import com.aegisone.corebanking.common.entity.Transaction;
import com.aegisone.corebanking.common.entity.TransactionStatus;
import com.aegisone.corebanking.common.entity.TransactionType;
import com.aegisone.corebanking.common.event.AccountEventType;
import com.aegisone.corebanking.common.event.MoneyDepositedEvent;
import com.aegisone.corebanking.common.exception.InvalidAccountStatusException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class DepositMoneyHelper {

    public BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    public void validateActiveAccount(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountStatusException(AccountConstants.MSG_ACCOUNT_NOT_ACTIVE + account.getStatus());
        }
    }

    public Transaction buildTransaction(Account account, DepositMoneyRequest request, BigDecimal amount) {
        return Transaction.builder()
                .idempotencyKey(request.getIdempotencyKey())
                .transactionType(TransactionType.DEPOSIT)
                .sourceAccountId(AccountConstants.SYSTEM_CASH_ACCOUNT_ID)
                .targetAccountId(account.getId())
                .amount(amount)
                .currency(account.getCurrency())
                .status(TransactionStatus.SUCCESS)
                .description(request.getDescription() != null ? request.getDescription() : "Cash deposit")
                .build();
    }

    public List<LedgerEntry> buildLedgerEntries(Transaction transaction, Account account, BigDecimal amount, BigDecimal newBalance) {
        LedgerEntry creditCustomer = LedgerEntry.builder()
                .transactionId(transaction.getId())
                .accountId(account.getId())
                .entryType(LedgerEntryType.CREDIT)
                .amount(amount)
                .balanceAfter(newBalance)
                .currency(account.getCurrency())
                .build();

        LedgerEntry debitVault = LedgerEntry.builder()
                .transactionId(transaction.getId())
                .accountId(AccountConstants.SYSTEM_CASH_ACCOUNT_ID)
                .entryType(LedgerEntryType.DEBIT)
                .amount(amount)
                .balanceAfter(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .currency(account.getCurrency())
                .build();

        return List.of(creditCustomer, debitVault);
    }

    public MoneyDepositedEvent toEvent(Transaction transaction, Account account, BigDecimal amount, BigDecimal newBalance) {
        return MoneyDepositedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType(AccountEventType.MONEY_DEPOSITED)
                .accountId(account.getId())
                .transactionId(transaction.getId())
                .amount(amount)
                .newBalance(newBalance)
                .currency(account.getCurrency())
                .timestamp(Instant.now())
                .build();
    }

    public DepositMoneyResponse toResponse(Transaction transaction, Account account) {
        return DepositMoneyResponse.builder()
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
