package com.aegisone.creditcard.api.getlimit.service.impl;

import com.aegisone.creditcard.api.getlimit.dto.CardLimitResponse;
import com.aegisone.creditcard.api.getlimit.helper.GetLimitHelper;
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
class GetLimitServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;

    private GetLimitServiceImpl getLimitService;

    @BeforeEach
    void setUp() {
        getLimitService = new GetLimitServiceImpl(creditCardRepository, new GetLimitHelper());
    }

    @Test
    void getLimit_Success_ReturnsLimitAndUtilizationPercent() {
        UUID cardId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .creditLimit(new BigDecimal("4000.00"))
                .availableLimit(new BigDecimal("2500.00"))
                .outstandingBalance(new BigDecimal("1500.00"))
                .dailySpendingLimit(new BigDecimal("1000.00"))
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));

        CardLimitResponse response = getLimitService.getLimit(cardId);

        assertEquals(cardId, response.getCardId());
        assertEquals(new BigDecimal("37.50"), response.getCreditUtilizationPercent());
    }

    @Test
    void getLimit_NotFound_ThrowsCardNotFoundException() {
        UUID cardId = UUID.randomUUID();
        when(creditCardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> getLimitService.getLimit(cardId));
    }
}
