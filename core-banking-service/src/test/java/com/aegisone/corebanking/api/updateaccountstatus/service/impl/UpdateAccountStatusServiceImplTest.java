package com.aegisone.corebanking.api.updateaccountstatus.service.impl;

import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusRequest;
import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusResponse;
import com.aegisone.corebanking.api.updateaccountstatus.helper.UpdateAccountStatusHelper;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.entity.AccountType;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateAccountStatusServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    private UpdateAccountStatusServiceImpl updateAccountStatusService;

    @BeforeEach
    void setUp() {
        updateAccountStatusService = new UpdateAccountStatusServiceImpl(
                accountRepository,
                new UpdateAccountStatusHelper()
        );
    }

    @Test
    void updateAccountStatus_Success_UpdatesAndReturnsAccount() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .accountNumber("AOB1234567890")
                .customerId("CUST-1001")
                .accountHolderName("Alice Morgan")
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("1000.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateAccountStatusResponse response = updateAccountStatusService.updateAccountStatus(
                accountId,
                new UpdateAccountStatusRequest(AccountStatus.BLOCKED)
        );

        assertEquals(AccountStatus.BLOCKED, response.getStatus());
        verify(accountRepository).save(account);
    }

    @Test
    void updateAccountStatus_NotFound_ThrowsAccountNotFoundException() {
        UUID accountId = UUID.randomUUID();
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(
                AccountNotFoundException.class,
                () -> updateAccountStatusService.updateAccountStatus(accountId, new UpdateAccountStatusRequest(AccountStatus.BLOCKED))
        );
    }

    @Test
    void updateAccountStatus_ClosedAccount_ThrowsInvalidAccountStatusException() {
        UUID accountId = UUID.randomUUID();
        Account closedAccount = Account.builder()
                .id(accountId)
                .status(AccountStatus.CLOSED)
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(closedAccount));

        assertThrows(
                InvalidAccountStatusException.class,
                () -> updateAccountStatusService.updateAccountStatus(accountId, new UpdateAccountStatusRequest(AccountStatus.ACTIVE))
        );
        verify(accountRepository, never()).save(any());
    }
}
