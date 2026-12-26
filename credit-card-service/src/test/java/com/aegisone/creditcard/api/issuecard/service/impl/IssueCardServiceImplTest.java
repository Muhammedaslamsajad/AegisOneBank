package com.aegisone.creditcard.api.issuecard.service.impl;

import com.aegisone.creditcard.api.issuecard.dto.IssueCardRequest;
import com.aegisone.creditcard.api.issuecard.dto.IssueCardResponse;
import com.aegisone.creditcard.api.issuecard.helper.IssueCardHelper;
import com.aegisone.creditcard.common.client.CoreBankingAccountResponse;
import com.aegisone.creditcard.common.client.CoreBankingClient;
import com.aegisone.creditcard.common.entity.CardNetwork;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CardType;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.event.CreditCardEventProducer;
import com.aegisone.creditcard.common.event.CreditCardEventType;
import com.aegisone.creditcard.common.exception.AccountValidationException;
import com.aegisone.creditcard.common.exception.CoreBankingServiceException;
import com.aegisone.creditcard.common.exception.InvalidLimitException;
import com.aegisone.creditcard.common.repository.CreditCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IssueCardServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;
    @Mock
    private CoreBankingClient coreBankingClient;
    @Mock
    private CreditCardEventProducer creditCardEventProducer;

    private IssueCardServiceImpl issueCardService;

    @BeforeEach
    void setUp() {
        issueCardService = new IssueCardServiceImpl(
                creditCardRepository,
                coreBankingClient,
                new IssueCardHelper(),
                creditCardEventProducer
        );
    }

    @Test
    void issueCard_Success_ValidatesAccountSavesMaskedCardAndPublishesEvent() {
        UUID accountId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();

        CoreBankingAccountResponse account = CoreBankingAccountResponse.builder()
                .id(accountId)
                .customerId("CUST-1001")
                .status("ACTIVE")
                .build();

        IssueCardRequest request = IssueCardRequest.builder()
                .accountId(accountId)
                .customerId("CUST-1001")
                .cardNetwork(CardNetwork.VISA)
                .cardType(CardType.VIRTUAL)
                .creditLimit(new BigDecimal("5000.00"))
                .dailySpendingLimit(new BigDecimal("1000.00"))
                .build();

        when(coreBankingClient.getAccount(accountId)).thenReturn(account);
        when(creditCardRepository.save(any(CreditCard.class))).thenAnswer(inv -> {
            CreditCard card = inv.getArgument(0);
            card.setId(cardId);
            card.setCreatedAt(Instant.now());
            return card;
        });

        IssueCardResponse response = issueCardService.issueCard(request);

        assertNotNull(response);
        assertEquals(cardId, response.getId());
        assertTrue(response.getMaskedCardNumber().startsWith("****-****-****-"));
        assertEquals(4, response.getLastFourDigits().length());
        assertEquals(CardStatus.PENDING_ACTIVATION, response.getStatus());
        assertEquals(new BigDecimal("5000.00"), response.getAvailableLimit());
        assertEquals(new BigDecimal("0.00"), response.getCreditUtilizationPercent());

        verify(creditCardEventProducer).publishCardEvent(eq(CreditCardEventType.CARD_ISSUED), any(CreditCard.class));
    }

    @Test
    void issueCard_AccountInactive_ThrowsAccountValidationException() {
        UUID accountId = UUID.randomUUID();
        CoreBankingAccountResponse blockedAccount = CoreBankingAccountResponse.builder()
                .id(accountId)
                .customerId("CUST-1001")
                .status("BLOCKED")
                .build();

        IssueCardRequest request = IssueCardRequest.builder()
                .accountId(accountId)
                .customerId("CUST-1001")
                .cardNetwork(CardNetwork.MASTERCARD)
                .cardType(CardType.PHYSICAL)
                .creditLimit(new BigDecimal("3000.00"))
                .build();

        when(coreBankingClient.getAccount(accountId)).thenReturn(blockedAccount);

        assertThrows(AccountValidationException.class, () -> issueCardService.issueCard(request));
        verify(creditCardRepository, never()).save(any());
        verify(creditCardEventProducer, never()).publishCardEvent(any(), any());
    }

    @Test
    void issueCard_CustomerMismatch_ThrowsAccountValidationException() {
        UUID accountId = UUID.randomUUID();
        CoreBankingAccountResponse account = CoreBankingAccountResponse.builder()
                .id(accountId)
                .customerId("CUST-9999")
                .status("ACTIVE")
                .build();

        IssueCardRequest request = IssueCardRequest.builder()
                .accountId(accountId)
                .customerId("CUST-1001")
                .cardNetwork(CardNetwork.VISA)
                .cardType(CardType.VIRTUAL)
                .creditLimit(new BigDecimal("3000.00"))
                .build();

        when(coreBankingClient.getAccount(accountId)).thenReturn(account);

        assertThrows(AccountValidationException.class, () -> issueCardService.issueCard(request));
        verify(creditCardRepository, never()).save(any());
    }

    @Test
    void issueCard_CoreBankingUnavailable_ThrowsCoreBankingServiceException() {
        UUID accountId = UUID.randomUUID();
        IssueCardRequest request = IssueCardRequest.builder()
                .accountId(accountId)
                .customerId("CUST-1001")
                .cardNetwork(CardNetwork.VISA)
                .cardType(CardType.VIRTUAL)
                .creditLimit(new BigDecimal("3000.00"))
                .build();

        when(coreBankingClient.getAccount(accountId))
                .thenThrow(new CoreBankingServiceException("Core Banking Service is unavailable"));

        assertThrows(CoreBankingServiceException.class, () -> issueCardService.issueCard(request));
        verify(creditCardRepository, never()).save(any());
    }

    @Test
    void issueCard_DailyLimitExceedsCreditLimit_ThrowsInvalidLimitException() {
        UUID accountId = UUID.randomUUID();
        CoreBankingAccountResponse account = CoreBankingAccountResponse.builder()
                .id(accountId)
                .customerId("CUST-1001")
                .status("ACTIVE")
                .build();

        IssueCardRequest request = IssueCardRequest.builder()
                .accountId(accountId)
                .customerId("CUST-1001")
                .cardNetwork(CardNetwork.VISA)
                .cardType(CardType.VIRTUAL)
                .creditLimit(new BigDecimal("1000.00"))
                .dailySpendingLimit(new BigDecimal("1500.00"))
                .build();

        when(coreBankingClient.getAccount(accountId)).thenReturn(account);

        assertThrows(InvalidLimitException.class, () -> issueCardService.issueCard(request));
        verify(creditCardRepository, never()).save(any());
    }
}
