package com.aegisone.creditcard.api.updatecardstatus.service.impl;

import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusRequest;
import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusResponse;
import com.aegisone.creditcard.api.updatecardstatus.helper.UpdateCardStatusHelper;
import com.aegisone.creditcard.api.updatecardstatus.service.UpdateCardStatusService;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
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
public class UpdateCardStatusServiceImpl implements UpdateCardStatusService {

    private final CreditCardRepository creditCardRepository;
    private final UpdateCardStatusHelper updateCardStatusHelper;
    private final CreditCardEventProducer creditCardEventProducer;

    @Override
    @Transactional
    public UpdateCardStatusResponse updateCardStatus(UUID cardId, UpdateCardStatusRequest request) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(CreditCardConstants.MSG_CARD_NOT_FOUND + cardId));

        updateCardStatusHelper.validateTransition(card.getStatus(), request.getStatus());
        card.setStatus(request.getStatus());
        CreditCard updatedCard = creditCardRepository.save(card);

        creditCardEventProducer.publishCardEvent(CreditCardEventType.CARD_STATUS_UPDATED, updatedCard);
        return updateCardStatusHelper.toResponse(updatedCard);
    }
}
