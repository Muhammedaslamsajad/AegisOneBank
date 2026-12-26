package com.aegisone.creditcard.api.getcard.service.impl;

import com.aegisone.creditcard.api.getcard.dto.CreditCardResponse;
import com.aegisone.creditcard.api.getcard.helper.GetCardHelper;
import com.aegisone.creditcard.api.getcard.service.GetCardService;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.exception.CardNotFoundException;
import com.aegisone.creditcard.common.repository.CreditCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetCardServiceImpl implements GetCardService {

    private final CreditCardRepository creditCardRepository;
    private final GetCardHelper getCardHelper;

    @Override
    @Transactional(readOnly = true)
    public CreditCardResponse getCardById(UUID cardId) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(CreditCardConstants.MSG_CARD_NOT_FOUND + cardId));
        return getCardHelper.toResponse(card);
    }
}
