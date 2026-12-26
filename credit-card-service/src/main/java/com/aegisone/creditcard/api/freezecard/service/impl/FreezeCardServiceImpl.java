package com.aegisone.creditcard.api.freezecard.service.impl;

import com.aegisone.creditcard.api.freezecard.dto.FreezeCardResponse;
import com.aegisone.creditcard.api.freezecard.helper.FreezeCardHelper;
import com.aegisone.creditcard.api.freezecard.service.FreezeCardService;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.event.CreditCardEventProducer;
import com.aegisone.creditcard.common.event.CreditCardEventType;
import com.aegisone.creditcard.common.exception.CardNotFoundException;
import com.aegisone.creditcard.common.repository.CreditCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FreezeCardServiceImpl implements FreezeCardService {

    private final CreditCardRepository creditCardRepository;
    private final FreezeCardHelper freezeCardHelper;
    private final CreditCardEventProducer creditCardEventProducer;

    @Override
    @Transactional
    public FreezeCardResponse freezeCard(UUID cardId) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(CreditCardConstants.MSG_CARD_NOT_FOUND + cardId));

        freezeCardHelper.validateCanFreeze(card);
        card.setStatus(CardStatus.FROZEN);
        CreditCard updatedCard = creditCardRepository.save(card);

        creditCardEventProducer.publishCardEvent(CreditCardEventType.CARD_FROZEN, updatedCard);
        return freezeCardHelper.toResponse(updatedCard);
    }
}
