package com.aegisone.corebanking.api.checkbalance.service.impl;

import com.aegisone.corebanking.api.checkbalance.dto.CheckBalanceResponse;
import com.aegisone.corebanking.api.checkbalance.helper.CheckBalanceHelper;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.exception.AccountNotFoundException;
import com.aegisone.corebanking.common.exception.InvalidAccountStatusException;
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
class CheckBalanceServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    private CheckBalanceServiceImpl checkBalanceService;

    @BeforeEach
    void setUp() {
        checkBalanceService = new CheckBalanceServiceImpl(accountRepository, new CheckBalanceHelper());
    }

    @Test
    void checkBalance_ActiveAccount_ReturnsBalance() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .accountNumber("AOB1234567890")
                .balance(new BigDecimal("4250.75"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        CheckBalanceResponse response = checkBalanceService.checkBalance(accountId);

        assertEquals(accountId, response.getAccountId());
        assertEquals("AOB1234567890", response.getAccountNumber());
        assertEquals(new BigDecimal("4250.75"), response.getBalance());
        assertEquals("USD", response.getCurrency());
    }

    @Test
    void checkBalance_NotFound_ThrowsAccountNotFoundException() {
        UUID accountId = UUID.randomUUID();
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> checkBalanceService.checkBalance(accountId));
    }

    @Test
    void checkBalance_BlockedAccount_ThrowsInvalidAccountStatusException() {
        UUID accountId = UUID.randomUUID();
        Account blockedAccount = Account.builder()
                .id(accountId)
                .status(AccountStatus.BLOCKED)
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(blockedAccount));

        assertThrows(InvalidAccountStatusException.class, () -> checkBalanceService.checkBalance(accountId));
    }

    @Test
    void checkBalance_ClosedAccount_ThrowsInvalidAccountStatusException() {
        UUID accountId = UUID.randomUUID();
        Account closedAccount = Account.builder()
                .id(accountId)
                .status(AccountStatus.CLOSED)
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(closedAccount));

        assertThrows(InvalidAccountStatusException.class, () -> checkBalanceService.checkBalance(accountId));
    }
}
