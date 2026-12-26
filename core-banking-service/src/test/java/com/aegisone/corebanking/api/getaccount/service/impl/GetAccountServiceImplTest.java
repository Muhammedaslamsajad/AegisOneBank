package com.aegisone.corebanking.api.getaccount.service.impl;

import com.aegisone.corebanking.api.getaccount.dto.AccountResponse;
import com.aegisone.corebanking.api.getaccount.helper.GetAccountHelper;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.entity.AccountType;
import com.aegisone.corebanking.common.exception.AccountNotFoundException;
import com.aegisone.corebanking.common.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetAccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    private GetAccountServiceImpl getAccountService;

    @BeforeEach
    void setUp() {
        getAccountService = new GetAccountServiceImpl(accountRepository, new GetAccountHelper());
    }

    @Test
    void getAccountById_Success_ReturnsAccountResponse() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .accountNumber("AOB1234567890")
                .customerId("CUST-1001")
                .accountHolderName("Alice Morgan")
                .accountType(AccountType.CURRENT)
                .balance(new BigDecimal("2500.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        AccountResponse response = getAccountService.getAccountById(accountId);

        assertEquals(accountId, response.getId());
        assertEquals("AOB1234567890", response.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE, response.getStatus());
        assertEquals(new BigDecimal("2500.00"), response.getBalance());
    }

    @Test
    void getAccountById_NotFound_ThrowsAccountNotFoundException() {
        UUID accountId = UUID.randomUUID();
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> getAccountService.getAccountById(accountId));
    }
}
