package com.aegisone.creditcard.api.unfreezecard.helper;

import com.aegisone.creditcard.api.unfreezecard.dto.UnfreezeCardResponse;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.exception.InvalidCardStatusException;
import org.springframework.stereotype.Component;

@Component
public class UnfreezeCardHelper {

    public void validateCanUnfreeze(CreditCard card) {
        if (card.getStatus() != CardStatus.FROZEN) {
            throw new InvalidCardStatusException(CreditCardConstants.MSG_ONLY_FROZEN_CAN_UNFREEZE + card.getStatus());
        }
    }

    public UnfreezeCardResponse toResponse(CreditCard card) {
        return UnfreezeCardResponse.builder()
                .id(card.getId())
                .maskedCardNumber(card.getMaskedCardNumber())
                .status(card.getStatus())
                .updatedAt(card.getUpdatedAt())
                .build();
    }
}
