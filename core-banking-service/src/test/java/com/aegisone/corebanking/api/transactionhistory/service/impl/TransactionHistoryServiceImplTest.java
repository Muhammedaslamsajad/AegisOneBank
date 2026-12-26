package com.aegisone.corebanking.api.transactionhistory.service.impl;

import com.aegisone.corebanking.api.transactionhistory.dto.TransactionHistoryResponse;
import com.aegisone.corebanking.api.transactionhistory.helper.TransactionHistoryHelper;
import com.aegisone.corebanking.common.entity.LedgerEntry;
import com.aegisone.corebanking.common.entity.LedgerEntryType;
import com.aegisone.corebanking.common.exception.AccountNotFoundException;
import com.aegisone.corebanking.common.repository.AccountRepository;
import com.aegisone.corebanking.common.repository.LedgerEntryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionHistoryServiceImplTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    private TransactionHistoryServiceImpl transactionHistoryService;

    @BeforeEach
    void setUp() {
        transactionHistoryService = new TransactionHistoryServiceImpl(
                accountRepository,
                ledgerEntryRepository,
                new TransactionHistoryHelper()
        );
    }

    @Test
    void getTransactionHistory_Success_ReturnsPaginatedEntries() {
        UUID accountId = UUID.randomUUID();
        UUID txId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        LedgerEntry entry = LedgerEntry.builder()
                .id(UUID.randomUUID())
                .transactionId(txId)
                .accountId(accountId)
                .entryType(LedgerEntryType.CREDIT)
                .amount(new BigDecimal("250.00"))
                .balanceAfter(new BigDecimal("1250.00"))
                .currency("USD")
                .createdAt(Instant.now())
                .build();

        when(accountRepository.existsById(accountId)).thenReturn(true);
        when(ledgerEntryRepository.findByAccountIdOrderByCreatedAtDesc(accountId, pageable))
                .thenReturn(new PageImpl<>(List.of(entry), pageable, 1));

        Page<TransactionHistoryResponse> result = transactionHistoryService.getTransactionHistory(accountId, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(txId, result.getContent().get(0).getTransactionId());
        assertEquals(LedgerEntryType.CREDIT, result.getContent().get(0).getEntryType());
        assertEquals(new BigDecimal("1250.00"), result.getContent().get(0).getBalanceAfter());
    }

    @Test
    void getTransactionHistory_AccountNotFound_ThrowsAccountNotFoundException() {
        UUID accountId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        when(accountRepository.existsById(accountId)).thenReturn(false);

        assertThrows(
                AccountNotFoundException.class,
                () -> transactionHistoryService.getTransactionHistory(accountId, pageable)
        );
    }
}
