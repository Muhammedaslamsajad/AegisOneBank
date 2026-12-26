package com.aegisone.corebanking.api.createaccount.service.impl;

import com.aegisone.corebanking.api.createaccount.dto.CreateAccountRequest;
import com.aegisone.corebanking.api.createaccount.dto.CreateAccountResponse;
import com.aegisone.corebanking.api.createaccount.helper.CreateAccountHelper;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.entity.AccountType;
import com.aegisone.corebanking.common.event.AccountCreatedEvent;
import com.aegisone.corebanking.common.event.AccountEventProducer;
import com.aegisone.corebanking.common.event.AccountEventType;
import com.aegisone.corebanking.common.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateAccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountEventProducer accountEventProducer;

    private CreateAccountServiceImpl createAccountService;

    @BeforeEach
    void setUp() {
        createAccountService = new CreateAccountServiceImpl(
                accountRepository,
                new CreateAccountHelper(),
                accountEventProducer
        );
    }

    @Test
    void createAccount_Success_SavesAccountAndPublishesKafkaEvent() {
        CreateAccountRequest request = CreateAccountRequest.builder()
                .customerId("CUST-1001")
                .accountHolderName("Alice Morgan")
                .accountType(AccountType.SAVINGS)
                .initialDeposit(new BigDecimal("1500.50"))
                .currency("USD")
                .build();

        UUID accountId = UUID.randomUUID();
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setId(accountId);
            account.setCreatedAt(Instant.now());
            return account;
        });

        CreateAccountResponse response = createAccountService.createAccount(request);

        assertNotNull(response);
        assertEquals(accountId, response.getId());
        assertEquals("CUST-1001", response.getCustomerId());
        assertEquals("Alice Morgan", response.getAccountHolderName());
        assertEquals(AccountType.SAVINGS, response.getAccountType());
        assertEquals(new BigDecimal("1500.50"), response.getBalance());
        assertEquals("USD", response.getCurrency());
        assertEquals(AccountStatus.ACTIVE, response.getStatus());

        ArgumentCaptor<AccountCreatedEvent> eventCaptor = ArgumentCaptor.forClass(AccountCreatedEvent.class);
        verify(accountEventProducer).publishAccountCreated(eventCaptor.capture());

        AccountCreatedEvent publishedEvent = eventCaptor.getValue();
        assertEquals(AccountEventType.ACCOUNT_CREATED, publishedEvent.getEventType());
        assertEquals(accountId, publishedEvent.getAccountId());
        assertEquals("CUST-1001", publishedEvent.getCustomerId());
        assertEquals(new BigDecimal("1500.50"), publishedEvent.getInitialBalance());
        assertEquals(AccountStatus.ACTIVE, publishedEvent.getStatus());
    }
}
