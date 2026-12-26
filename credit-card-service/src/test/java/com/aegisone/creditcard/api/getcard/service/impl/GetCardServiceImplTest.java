package com.aegisone.creditcard.api.getcard.service.impl;

import com.aegisone.creditcard.api.getcard.dto.CreditCardResponse;
import com.aegisone.creditcard.api.getcard.helper.GetCardHelper;
import com.aegisone.creditcard.common.entity.CardNetwork;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CardType;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.exception.CardNotFoundException;
import com.aegisone.creditcard.common.repository.CreditCardRepository;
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
class GetCardServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;

    private GetCardServiceImpl getCardService;

    @BeforeEach
    void setUp() {
        getCardService = new GetCardServiceImpl(creditCardRepository, new GetCardHelper());
    }

    @Test
    void getCardById_Success_ReturnsCardWithUtilization() {
        UUID cardId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .maskedCardNumber("****-****-****-4321")
                .lastFourDigits("4321")
                .cardToken(UUID.randomUUID())
                .cardNetwork(CardNetwork.VISA)
                .cardType(CardType.PHYSICAL)
                .accountId(accountId)
                .customerId("CUST-1001")
                .status(CardStatus.ACTIVE)
                .creditLimit(new BigDecimal("5000.00"))
                .availableLimit(new BigDecimal("4000.00"))
                .outstandingBalance(new BigDecimal("1000.00"))
                .dailySpendingLimit(new BigDecimal("1500.00"))
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));

        CreditCardResponse response = getCardService.getCardById(cardId);

        assertEquals(cardId, response.getId());
        assertEquals(accountId, response.getAccountId());
        assertEquals(new BigDecimal("20.00"), response.getCreditUtilizationPercent());
    }

    @Test
    void getCardById_NotFound_ThrowsCardNotFoundException() {
        UUID cardId = UUID.randomUUID();
        when(creditCardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> getCardService.getCardById(cardId));
    }
}
