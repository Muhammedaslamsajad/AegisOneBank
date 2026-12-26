package com.aegisone.corebanking.api.withdrawmoney.service.impl;

import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyRequest;
import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyResponse;
import com.aegisone.corebanking.api.withdrawmoney.helper.WithdrawMoneyHelper;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.entity.LedgerEntry;
import com.aegisone.corebanking.common.entity.LedgerEntryType;
import com.aegisone.corebanking.common.entity.Transaction;
import com.aegisone.corebanking.common.entity.TransactionStatus;
import com.aegisone.corebanking.common.exception.DuplicateTransactionException;
import com.aegisone.corebanking.common.exception.InsufficientBalanceException;
import com.aegisone.corebanking.common.exception.InvalidAccountStatusException;
import com.aegisone.corebanking.common.repository.AccountRepository;
import com.aegisone.corebanking.common.repository.LedgerEntryRepository;
import com.aegisone.corebanking.common.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WithdrawMoneyServiceImplTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    private WithdrawMoneyServiceImpl withdrawMoneyService;

    @BeforeEach
    void setUp() {
        withdrawMoneyService = new WithdrawMoneyServiceImpl(
                accountRepository,
                transactionRepository,
                ledgerEntryRepository,
                new WithdrawMoneyHelper()
        );
    }

    @Test
    void withdrawMoney_Success_DebitsBalanceAndCreatesDoubleEntry() {
        UUID accountId = UUID.randomUUID();
        UUID txId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .balance(new BigDecimal("500.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        WithdrawMoneyRequest request = WithdrawMoneyRequest.builder()
                .idempotencyKey("wdr-key-1")
                .amount(new BigDecimal("200.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("wdr-key-1")).thenReturn(false);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction tx = inv.getArgument(0);
            tx.setId(txId);
            tx.setCreatedAt(Instant.now());
            return tx;
        });

        WithdrawMoneyResponse response = withdrawMoneyService.withdrawMoney(accountId, request);

        assertEquals(new BigDecimal("300.00"), response.getNewBalance());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<LedgerEntry>> ledgerCaptor = ArgumentCaptor.forClass(List.class);
        verify(ledgerEntryRepository).saveAll(ledgerCaptor.capture());
        List<LedgerEntry> entries = ledgerCaptor.getValue();
        assertEquals(2, entries.size());
        assertEquals(LedgerEntryType.DEBIT, entries.get(0).getEntryType());
        assertEquals(accountId, entries.get(0).getAccountId());
        assertEquals(new BigDecimal("300.00"), entries.get(0).getBalanceAfter());
        assertEquals(LedgerEntryType.CREDIT, entries.get(1).getEntryType());
        assertEquals(AccountConstants.SYSTEM_CASH_ACCOUNT_ID, entries.get(1).getAccountId());
    }

    @Test
    void withdrawMoney_DuplicateIdempotencyKey_ThrowsDuplicateTransactionException() {
        UUID accountId = UUID.randomUUID();
        WithdrawMoneyRequest request = WithdrawMoneyRequest.builder()
                .idempotencyKey("dup-wdr")
                .amount(new BigDecimal("50.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("dup-wdr")).thenReturn(true);

        assertThrows(DuplicateTransactionException.class, () -> withdrawMoneyService.withdrawMoney(accountId, request));
        verify(accountRepository, never()).save(any());
    }

    @Test
    void withdrawMoney_InsufficientBalance_ThrowsInsufficientBalanceException() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .balance(new BigDecimal("100.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();
        WithdrawMoneyRequest request = WithdrawMoneyRequest.builder()
                .idempotencyKey("wdr-key-2")
                .amount(new BigDecimal("150.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("wdr-key-2")).thenReturn(false);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        assertThrows(InsufficientBalanceException.class, () -> withdrawMoneyService.withdrawMoney(accountId, request));
        verify(accountRepository, never()).save(any());
    }

    @Test
    void withdrawMoney_ClosedAccount_ThrowsInvalidAccountStatusException() {
        UUID accountId = UUID.randomUUID();
        Account closed = Account.builder()
                .id(accountId)
                .balance(new BigDecimal("1000.00"))
                .currency("USD")
                .status(AccountStatus.CLOSED)
                .build();
        WithdrawMoneyRequest request = WithdrawMoneyRequest.builder()
                .idempotencyKey("wdr-key-3")
                .amount(new BigDecimal("50.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("wdr-key-3")).thenReturn(false);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(closed));

        assertThrows(InvalidAccountStatusException.class, () -> withdrawMoneyService.withdrawMoney(accountId, request));
        verify(accountRepository, never()).save(any());
    }
}
