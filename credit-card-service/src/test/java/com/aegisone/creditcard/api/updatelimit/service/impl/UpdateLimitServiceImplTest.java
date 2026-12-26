package com.aegisone.creditcard.api.updatelimit.service.impl;

import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitRequest;
import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitResponse;
import com.aegisone.creditcard.api.updatelimit.helper.UpdateLimitHelper;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.event.CreditCardEventProducer;
import com.aegisone.creditcard.common.event.CreditCardEventType;
import com.aegisone.creditcard.common.exception.InvalidCardStatusException;
import com.aegisone.creditcard.common.exception.InvalidLimitException;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateLimitServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;
    @Mock
    private CreditCardEventProducer creditCardEventProducer;

    private UpdateLimitServiceImpl updateLimitService;

    @BeforeEach
    void setUp() {
        updateLimitService = new UpdateLimitServiceImpl(
                creditCardRepository,
                new UpdateLimitHelper(),
                creditCardEventProducer
        );
    }

    @Test
    void updateLimit_Success_RecalculatesAvailableLimitAndUtilization() {
        UUID cardId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .status(CardStatus.ACTIVE)
                .creditLimit(new BigDecimal("5000.00"))
                .availableLimit(new BigDecimal("3000.00"))
                .outstandingBalance(new BigDecimal("2000.00"))
                .dailySpendingLimit(new BigDecimal("1000.00"))
                .build();

        UpdateLimitRequest request = UpdateLimitRequest.builder()
                .creditLimit(new BigDecimal("8000.00"))
                .dailySpendingLimit(new BigDecimal("2000.00"))
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(creditCardRepository.save(any(CreditCard.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateLimitResponse response = updateLimitService.updateLimit(cardId, request);

        assertEquals(new BigDecimal("8000.00"), response.getCreditLimit());
        assertEquals(new BigDecimal("6000.00"), response.getAvailableLimit());
        assertEquals(new BigDecimal("2000.00"), response.getDailySpendingLimit());
        assertEquals(new BigDecimal("25.00"), response.getCreditUtilizationPercent());
        verify(creditCardEventProducer).publishCardEvent(eq(CreditCardEventType.CARD_LIMIT_UPDATED), eq(card));
    }

    @Test
    void updateLimit_BelowOutstandingBalance_ThrowsInvalidLimitException() {
        UUID cardId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .status(CardStatus.ACTIVE)
                .creditLimit(new BigDecimal("5000.00"))
                .outstandingBalance(new BigDecimal("2000.00"))
                .dailySpendingLimit(new BigDecimal("1000.00"))
                .build();

        UpdateLimitRequest request = UpdateLimitRequest.builder()
                .creditLimit(new BigDecimal("1500.00"))
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));

        assertThrows(InvalidLimitException.class, () -> updateLimitService.updateLimit(cardId, request));
        verify(creditCardRepository, never()).save(any());
    }

    @Test
    void updateLimit_BlockedCard_ThrowsInvalidCardStatusException() {
        UUID cardId = UUID.randomUUID();
        CreditCard blockedCard = CreditCard.builder()
                .id(cardId)
                .status(CardStatus.BLOCKED)
                .build();

        UpdateLimitRequest request = UpdateLimitRequest.builder()
                .creditLimit(new BigDecimal("6000.00"))
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(blockedCard));

        assertThrows(InvalidCardStatusException.class, () -> updateLimitService.updateLimit(cardId, request));
        verify(creditCardRepository, never()).save(any());
    }
}
