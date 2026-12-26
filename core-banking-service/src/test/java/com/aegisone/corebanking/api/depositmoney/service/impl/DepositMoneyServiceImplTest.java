package com.aegisone.corebanking.api.depositmoney.service.impl;

import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyRequest;
import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyResponse;
import com.aegisone.corebanking.api.depositmoney.helper.DepositMoneyHelper;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.entity.AccountType;
import com.aegisone.corebanking.common.entity.LedgerEntry;
import com.aegisone.corebanking.common.entity.LedgerEntryType;
import com.aegisone.corebanking.common.entity.Transaction;
import com.aegisone.corebanking.common.entity.TransactionStatus;
import com.aegisone.corebanking.common.event.AccountEventProducer;
import com.aegisone.corebanking.common.event.AccountEventType;
import com.aegisone.corebanking.common.event.MoneyDepositedEvent;
import com.aegisone.corebanking.common.exception.AccountNotFoundException;
import com.aegisone.corebanking.common.exception.DuplicateTransactionException;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepositMoneyServiceImplTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private LedgerEntryRepository ledgerEntryRepository;
    @Mock
    private AccountEventProducer accountEventProducer;

    private DepositMoneyServiceImpl depositMoneyService;

    @BeforeEach
    void setUp() {
        depositMoneyService = new DepositMoneyServiceImpl(
                accountRepository,
                transactionRepository,
                ledgerEntryRepository,
                new DepositMoneyHelper(),
                accountEventProducer
        );
    }

    @Test
    void depositMoney_Success_CreditsBalanceCreatesDoubleEntryAndPublishesEvent() {
        UUID accountId = UUID.randomUUID();
        UUID txId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .accountNumber("AOB1000000001")
                .customerId("CUST-1")
                .accountHolderName("Alice")
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("1000.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        DepositMoneyRequest request = DepositMoneyRequest.builder()
                .idempotencyKey("dep-key-1")
                .amount(new BigDecimal("250.00"))
                .description("ATM deposit")
                .build();

        when(transactionRepository.existsByIdempotencyKey("dep-key-1")).thenReturn(false);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction tx = inv.getArgument(0);
            tx.setId(txId);
            tx.setCreatedAt(Instant.now());
            return tx;
        });

        DepositMoneyResponse response = depositMoneyService.depositMoney(accountId, request);

        assertNotNull(response);
        assertEquals(txId, response.getTransactionId());
        assertEquals(new BigDecimal("1250.00"), response.getNewBalance());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<LedgerEntry>> ledgerCaptor = ArgumentCaptor.forClass(List.class);
        verify(ledgerEntryRepository).saveAll(ledgerCaptor.capture());
        List<LedgerEntry> entries = ledgerCaptor.getValue();
        assertEquals(2, entries.size());
        assertEquals(LedgerEntryType.CREDIT, entries.get(0).getEntryType());
        assertEquals(accountId, entries.get(0).getAccountId());
        assertEquals(new BigDecimal("1250.00"), entries.get(0).getBalanceAfter());
        assertEquals(LedgerEntryType.DEBIT, entries.get(1).getEntryType());
        assertEquals(AccountConstants.SYSTEM_CASH_ACCOUNT_ID, entries.get(1).getAccountId());

        ArgumentCaptor<MoneyDepositedEvent> eventCaptor = ArgumentCaptor.forClass(MoneyDepositedEvent.class);
        verify(accountEventProducer).publishMoneyDepositedEvent(eventCaptor.capture());
        MoneyDepositedEvent event = eventCaptor.getValue();
        assertEquals(AccountEventType.MONEY_DEPOSITED, event.getEventType());
        assertEquals(accountId, event.getAccountId());
        assertEquals(txId, event.getTransactionId());
        assertEquals(new BigDecimal("250.00"), event.getAmount());
        assertEquals(new BigDecimal("1250.00"), event.getNewBalance());
    }

    @Test
    void depositMoney_DuplicateIdempotencyKey_ThrowsDuplicateTransactionException() {
        UUID accountId = UUID.randomUUID();
        DepositMoneyRequest request = DepositMoneyRequest.builder()
                .idempotencyKey("dup-key")
                .amount(new BigDecimal("100.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("dup-key")).thenReturn(true);

        assertThrows(DuplicateTransactionException.class, () -> depositMoneyService.depositMoney(accountId, request));
        verify(accountRepository, never()).save(any());
        verify(accountEventProducer, never()).publishMoneyDepositedEvent(any());
    }

    @Test
    void depositMoney_BlockedAccount_ThrowsInvalidAccountStatusException() {
        UUID accountId = UUID.randomUUID();
        Account blocked = Account.builder()
                .id(accountId)
                .balance(new BigDecimal("100.00"))
                .currency("USD")
                .status(AccountStatus.BLOCKED)
                .build();
        DepositMoneyRequest request = DepositMoneyRequest.builder()
                .idempotencyKey("dep-key-2")
                .amount(new BigDecimal("50.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("dep-key-2")).thenReturn(false);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(blocked));

        assertThrows(InvalidAccountStatusException.class, () -> depositMoneyService.depositMoney(accountId, request));
        verify(accountRepository, never()).save(any());
    }

    @Test
    void depositMoney_AccountNotFound_ThrowsAccountNotFoundException() {
        UUID accountId = UUID.randomUUID();
        DepositMoneyRequest request = DepositMoneyRequest.builder()
                .idempotencyKey("dep-key-3")
                .amount(new BigDecimal("50.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("dep-key-3")).thenReturn(false);
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> depositMoneyService.depositMoney(accountId, request));
    }
}
