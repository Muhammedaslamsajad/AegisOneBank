package com.aegisone.creditcard.api.updatelimit.service.impl;

import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitRequest;
import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitResponse;
import com.aegisone.creditcard.api.updatelimit.helper.UpdateLimitHelper;
import com.aegisone.creditcard.api.updatelimit.service.UpdateLimitService;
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
public class UpdateLimitServiceImpl implements UpdateLimitService {

    private final CreditCardRepository creditCardRepository;
    private final UpdateLimitHelper updateLimitHelper;
    private final CreditCardEventProducer creditCardEventProducer;

    @Override
    @Transactional
    public UpdateLimitResponse updateLimit(UUID cardId, UpdateLimitRequest request) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(CreditCardConstants.MSG_CARD_NOT_FOUND + cardId));

        updateLimitHelper.validateAndApplyLimits(card, request);
        CreditCard updatedCard = creditCardRepository.save(card);

        creditCardEventProducer.publishCardEvent(CreditCardEventType.CARD_LIMIT_UPDATED, updatedCard);
        return updateLimitHelper.toResponse(updatedCard);
    }
}
