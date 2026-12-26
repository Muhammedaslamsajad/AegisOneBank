package com.aegisone.creditcard.api.freezecard.service.impl;

import com.aegisone.creditcard.api.freezecard.dto.FreezeCardResponse;
import com.aegisone.creditcard.api.freezecard.helper.FreezeCardHelper;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.event.CreditCardEventProducer;
import com.aegisone.creditcard.common.event.CreditCardEventType;
import com.aegisone.creditcard.common.exception.InvalidCardStatusException;
import com.aegisone.creditcard.common.repository.CreditCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
class FreezeCardServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;
    @Mock
    private CreditCardEventProducer creditCardEventProducer;

    private FreezeCardServiceImpl freezeCardService;

    @BeforeEach
    void setUp() {
        freezeCardService = new FreezeCardServiceImpl(
                creditCardRepository,
                new FreezeCardHelper(),
                creditCardEventProducer
        );
    }

    @Test
    void freezeCard_ActiveCard_FreezesAndPublishesEvent() {
        UUID cardId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .maskedCardNumber("****-****-****-5678")
                .status(CardStatus.ACTIVE)
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(creditCardRepository.save(any(CreditCard.class))).thenAnswer(inv -> inv.getArgument(0));

        FreezeCardResponse response = freezeCardService.freezeCard(cardId);

        assertEquals(CardStatus.FROZEN, response.getStatus());
        verify(creditCardEventProducer).publishCardEvent(eq(CreditCardEventType.CARD_FROZEN), eq(card));
    }

    @Test
    void freezeCard_NonActiveCard_ThrowsInvalidCardStatusException() {
        UUID cardId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .status(CardStatus.PENDING_ACTIVATION)
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));

        assertThrows(InvalidCardStatusException.class, () -> freezeCardService.freezeCard(cardId));
        verify(creditCardRepository, never()).save(any());
    }
}
