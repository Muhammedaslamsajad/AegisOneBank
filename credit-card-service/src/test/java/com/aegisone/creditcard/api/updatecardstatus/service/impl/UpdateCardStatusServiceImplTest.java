package com.aegisone.creditcard.api.updatecardstatus.service.impl;

import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusRequest;
import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusResponse;
import com.aegisone.creditcard.api.updatecardstatus.helper.UpdateCardStatusHelper;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.event.CreditCardEventProducer;
import com.aegisone.creditcard.common.event.CreditCardEventType;
import com.aegisone.creditcard.common.exception.CardNotFoundException;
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
class UpdateCardStatusServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;
    @Mock
    private CreditCardEventProducer creditCardEventProducer;

    private UpdateCardStatusServiceImpl updateCardStatusService;

    @BeforeEach
    void setUp() {
        updateCardStatusService = new UpdateCardStatusServiceImpl(
                creditCardRepository,
                new UpdateCardStatusHelper(),
                creditCardEventProducer
        );
    }

    @Test
    void updateCardStatus_PendingToActive_SuccessAndPublishesEvent() {
        UUID cardId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(cardId)
                .maskedCardNumber("****-****-****-1234")
                .status(CardStatus.PENDING_ACTIVATION)
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(creditCardRepository.save(any(CreditCard.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateCardStatusResponse response = updateCardStatusService.updateCardStatus(
                cardId, new UpdateCardStatusRequest(CardStatus.ACTIVE));

        assertEquals(CardStatus.ACTIVE, response.getStatus());
        verify(creditCardEventProducer).publishCardEvent(eq(CreditCardEventType.CARD_STATUS_UPDATED), eq(card));
    }

    @Test
    void updateCardStatus_BlockedCard_ThrowsInvalidCardStatusException() {
        UUID cardId = UUID.randomUUID();
        CreditCard blockedCard = CreditCard.builder()
                .id(cardId)
                .status(CardStatus.BLOCKED)
                .build();

        when(creditCardRepository.findById(cardId)).thenReturn(Optional.of(blockedCard));

        assertThrows(
                InvalidCardStatusException.class,
                () -> updateCardStatusService.updateCardStatus(cardId, new UpdateCardStatusRequest(CardStatus.ACTIVE))
        );
        verify(creditCardRepository, never()).save(any());
    }

    @Test
    void updateCardStatus_NotFound_ThrowsCardNotFoundException() {
        UUID cardId = UUID.randomUUID();
        when(creditCardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThrows(
                CardNotFoundException.class,
                () -> updateCardStatusService.updateCardStatus(cardId, new UpdateCardStatusRequest(CardStatus.ACTIVE))
        );
    }
}
