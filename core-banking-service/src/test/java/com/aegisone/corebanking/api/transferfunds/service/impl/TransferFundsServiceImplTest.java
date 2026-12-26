package com.aegisone.corebanking.api.transferfunds.service.impl;

import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsRequest;
import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsResponse;
import com.aegisone.corebanking.api.transferfunds.helper.TransferFundsHelper;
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
class TransferFundsServiceImplTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    private TransferFundsServiceImpl transferFundsService;

    @BeforeEach
    void setUp() {
        transferFundsService = new TransferFundsServiceImpl(
                accountRepository,
                transactionRepository,
                ledgerEntryRepository,
                new TransferFundsHelper()
        );
    }

    @Test
    void transferFunds_Success_UpdatesBothBalancesAndCreatesDoubleEntry() {
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        UUID txId = UUID.randomUUID();

        Account source = Account.builder()
                .id(sourceId)
                .balance(new BigDecimal("1000.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();
        Account target = Account.builder()
                .id(targetId)
                .balance(new BigDecimal("200.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        TransferFundsRequest request = TransferFundsRequest.builder()
                .idempotencyKey("trf-key-1")
                .sourceAccountId(sourceId)
                .targetAccountId(targetId)
                .amount(new BigDecimal("350.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("trf-key-1")).thenReturn(false);
        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(source));
        when(accountRepository.findById(targetId)).thenReturn(Optional.of(target));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction tx = inv.getArgument(0);
            tx.setId(txId);
            tx.setCreatedAt(Instant.now());
            return tx;
        });

        TransferFundsResponse response = transferFundsService.transferFunds(request);

        assertEquals(new BigDecimal("650.00"), response.getSourceNewBalance());
        assertEquals(new BigDecimal("550.00"), response.getTargetNewBalance());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<LedgerEntry>> ledgerCaptor = ArgumentCaptor.forClass(List.class);
        verify(ledgerEntryRepository).saveAll(ledgerCaptor.capture());
        List<LedgerEntry> entries = ledgerCaptor.getValue();
        assertEquals(2, entries.size());
        assertEquals(LedgerEntryType.DEBIT, entries.get(0).getEntryType());
        assertEquals(sourceId, entries.get(0).getAccountId());
        assertEquals(new BigDecimal("650.00"), entries.get(0).getBalanceAfter());
        assertEquals(LedgerEntryType.CREDIT, entries.get(1).getEntryType());
        assertEquals(targetId, entries.get(1).getAccountId());
        assertEquals(new BigDecimal("550.00"), entries.get(1).getBalanceAfter());
    }

    @Test
    void transferFunds_DuplicateIdempotencyKey_ThrowsDuplicateTransactionException() {
        TransferFundsRequest request = TransferFundsRequest.builder()
                .idempotencyKey("dup-trf")
                .sourceAccountId(UUID.randomUUID())
                .targetAccountId(UUID.randomUUID())
                .amount(new BigDecimal("100.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("dup-trf")).thenReturn(true);

        assertThrows(DuplicateTransactionException.class, () -> transferFundsService.transferFunds(request));
        verify(accountRepository, never()).save(any());
    }

    @Test
    void transferFunds_InsufficientBalance_ThrowsInsufficientBalanceException() {
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        Account source = Account.builder()
                .id(sourceId)
                .balance(new BigDecimal("50.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();
        Account target = Account.builder()
                .id(targetId)
                .balance(new BigDecimal("200.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        TransferFundsRequest request = TransferFundsRequest.builder()
                .idempotencyKey("trf-key-2")
                .sourceAccountId(sourceId)
                .targetAccountId(targetId)
                .amount(new BigDecimal("100.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("trf-key-2")).thenReturn(false);
        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(source));
        when(accountRepository.findById(targetId)).thenReturn(Optional.of(target));

        assertThrows(InsufficientBalanceException.class, () -> transferFundsService.transferFunds(request));
        verify(accountRepository, never()).save(any());
    }

    @Test
    void transferFunds_TargetAccountBlocked_ThrowsInvalidAccountStatusException() {
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        Account source = Account.builder()
                .id(sourceId)
                .balance(new BigDecimal("500.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();
        Account target = Account.builder()
                .id(targetId)
                .balance(new BigDecimal("200.00"))
                .currency("USD")
                .status(AccountStatus.BLOCKED)
                .build();

        TransferFundsRequest request = TransferFundsRequest.builder()
                .idempotencyKey("trf-key-3")
                .sourceAccountId(sourceId)
                .targetAccountId(targetId)
                .amount(new BigDecimal("100.00"))
                .build();

        when(transactionRepository.existsByIdempotencyKey("trf-key-3")).thenReturn(false);
        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(source));
        when(accountRepository.findById(targetId)).thenReturn(Optional.of(target));

        assertThrows(InvalidAccountStatusException.class, () -> transferFundsService.transferFunds(request));
        verify(accountRepository, never()).save(any());
    }

    @Test
    void transferFunds_SameSourceAndTarget_ThrowsIllegalArgumentException() {
        UUID sameId = UUID.randomUUID();
        TransferFundsRequest request = TransferFundsRequest.builder()
                .idempotencyKey("trf-key-4")
                .sourceAccountId(sameId)
                .targetAccountId(sameId)
                .amount(new BigDecimal("100.00"))
                .build();

        assertThrows(IllegalArgumentException.class, () -> transferFundsService.transferFunds(request));
    }
}
