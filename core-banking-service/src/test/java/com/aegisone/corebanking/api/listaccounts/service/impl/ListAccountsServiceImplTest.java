package com.aegisone.corebanking.api.listaccounts.service.impl;

import com.aegisone.corebanking.api.listaccounts.dto.AccountSummaryResponse;
import com.aegisone.corebanking.api.listaccounts.helper.ListAccountsHelper;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.entity.AccountType;
import com.aegisone.corebanking.common.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListAccountsServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    private ListAccountsServiceImpl listAccountsService;

    @BeforeEach
    void setUp() {
        listAccountsService = new ListAccountsServiceImpl(accountRepository, new ListAccountsHelper());
    }

    @Test
    void listAccounts_WithCustomerId_FiltersByCustomerId() {
        Account account = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("AOB1111222233")
                .customerId("CUST-2001")
                .accountHolderName("John Doe")
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("500.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountRepository.findByCustomerId("CUST-2001")).thenReturn(List.of(account));

        List<AccountSummaryResponse> result = listAccountsService.listAccounts("CUST-2001");

        assertEquals(1, result.size());
        assertEquals("CUST-2001", result.get(0).getCustomerId());
        verify(accountRepository).findByCustomerId("CUST-2001");
    }

    @Test
    void listAccounts_WithoutCustomerId_ReturnsAllAccounts() {
        Account account = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("AOB9999888877")
                .customerId("CUST-3001")
                .accountHolderName("Jane Roe")
                .accountType(AccountType.CURRENT)
                .balance(new BigDecimal("1200.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountRepository.findAll()).thenReturn(List.of(account));

        List<AccountSummaryResponse> result = listAccountsService.listAccounts(null);

        assertEquals(1, result.size());
        assertEquals("AOB9999888877", result.get(0).getAccountNumber());
        verify(accountRepository).findAll();
    }
}
