package com.aegisone.creditcard.api.unfreezecard.service.impl;

import com.aegisone.creditcard.api.unfreezecard.dto.UnfreezeCardResponse;
import com.aegisone.creditcard.api.unfreezecard.helper.UnfreezeCardHelper;
import com.aegisone.creditcard.api.unfreezecard.service.UnfreezeCardService;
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
public class UnfreezeCardServiceImpl implements UnfreezeCardService {

    private final CreditCardRepository creditCardRepository;
    private final UnfreezeCardHelper unfreezeCardHelper;
    private final CreditCardEventProducer creditCardEventProducer;

    @Override
    @Transactional
    public UnfreezeCardResponse unfreezeCard(UUID cardId) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(CreditCardConstants.MSG_CARD_NOT_FOUND + cardId));

        unfreezeCardHelper.validateCanUnfreeze(card);
        card.setStatus(CardStatus.ACTIVE);
        CreditCard updatedCard = creditCardRepository.save(card);

        creditCardEventProducer.publishCardEvent(CreditCardEventType.CARD_UNFROZEN, updatedCard);
        return unfreezeCardHelper.toResponse(updatedCard);
    }
}
