package com.aegisone.creditcard.api.unfreezecard.service.impl;

import com.aegisone.creditcard.api.unfreezecard.dto.UnfreezeCardResponse;
import com.aegisone.creditcard.api.unfreezecard.helper.UnfreezeCardHelper;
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
class UnfreezeCardServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;
    @Mock
    private CreditCardEventProducer creditCardEventProducer;

    private UnfreezeCardServiceImpl unfreezeCardService;

    @BeforeEach
    void setUp() {
        unfreezeCardService = new UnfreezeCardServiceImpl(
                creditCardRepository,
                new UnfreezeCardHelper(),
                creditCardEventProducer
        );
    }

    @Test
    void unfreezeCard_FrozenCard_ActivatesAndPublishesEvent() {
        UUID cardId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .maskedCardNumber("****-****-****-5678")
                .status(CardStatus.FROZEN)
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(creditCardRepository.save(any(CreditCard.class))).thenAnswer(inv -> inv.getArgument(0));

        UnfreezeCardResponse response = unfreezeCardService.unfreezeCard(cardId);

        assertEquals(CardStatus.ACTIVE, response.getStatus());
        verify(creditCardEventProducer).publishCardEvent(eq(CreditCardEventType.CARD_UNFROZEN), eq(card));
    }

    @Test
    void unfreezeCard_ActiveCard_ThrowsInvalidCardStatusException() {
        UUID cardId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .status(CardStatus.ACTIVE)
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));

        assertThrows(InvalidCardStatusException.class, () -> unfreezeCardService.unfreezeCard(cardId));
        verify(creditCardRepository, never()).save(any());
    }
}
