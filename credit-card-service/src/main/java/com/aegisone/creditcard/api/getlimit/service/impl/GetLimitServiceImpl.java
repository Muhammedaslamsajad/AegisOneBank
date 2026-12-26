package com.aegisone.creditcard.api.getlimit.service.impl;

import com.aegisone.creditcard.api.getlimit.dto.CardLimitResponse;
import com.aegisone.creditcard.api.getlimit.helper.GetLimitHelper;
import com.aegisone.creditcard.api.getlimit.service.GetLimitService;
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
public class GetLimitServiceImpl implements GetLimitService {

    private final CreditCardRepository creditCardRepository;
    private final GetLimitHelper getLimitHelper;

    @Override
    @Transactional(readOnly = true)
    public CardLimitResponse getLimit(UUID cardId) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(CreditCardConstants.MSG_CARD_NOT_FOUND + cardId));
        return getLimitHelper.toResponse(card);
    }
}
