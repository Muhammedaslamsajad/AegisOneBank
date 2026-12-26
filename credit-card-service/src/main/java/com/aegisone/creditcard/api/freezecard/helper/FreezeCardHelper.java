package com.aegisone.creditcard.api.freezecard.helper;

import com.aegisone.creditcard.api.freezecard.dto.FreezeCardResponse;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.exception.InvalidCardStatusException;
import org.springframework.stereotype.Component;

@Component
public class FreezeCardHelper {

    public void validateCanFreeze(CreditCard card) {
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new InvalidCardStatusException(CreditCardConstants.MSG_ONLY_ACTIVE_CAN_FREEZE + card.getStatus());
        }
    }

    public FreezeCardResponse toResponse(CreditCard card) {
        return FreezeCardResponse.builder()
                .id(card.getId())
                .maskedCardNumber(card.getMaskedCardNumber())
                .status(card.getStatus())
                .updatedAt(card.getUpdatedAt())
                .build();
    }
}
