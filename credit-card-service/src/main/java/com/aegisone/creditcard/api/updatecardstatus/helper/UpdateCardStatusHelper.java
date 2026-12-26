package com.aegisone.creditcard.api.updatecardstatus.helper;

import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusResponse;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.exception.InvalidCardStatusException;
import org.springframework.stereotype.Component;

@Component
public class UpdateCardStatusHelper {

    public void validateTransition(CardStatus currentStatus, CardStatus targetStatus) {
        if (currentStatus == CardStatus.BLOCKED || currentStatus == CardStatus.CLOSED) {
            throw new InvalidCardStatusException(CreditCardConstants.MSG_CANNOT_UPDATE_TERMINAL_CARD);
        }
        if (currentStatus == targetStatus) {
            throw new InvalidCardStatusException("Credit card is already in status: " + targetStatus);
        }
        if (targetStatus == CardStatus.PENDING_ACTIVATION) {
            throw new InvalidCardStatusException("Cannot transition credit card back to PENDING_ACTIVATION.");
        }
    }

    public UpdateCardStatusResponse toResponse(CreditCard card) {
        return UpdateCardStatusResponse.builder()
                .id(card.getId())
                .maskedCardNumber(card.getMaskedCardNumber())
                .accountId(card.getAccountId())
                .customerId(card.getCustomerId())
                .status(card.getStatus())
                .updatedAt(card.getUpdatedAt())
                .build();
    }
}
