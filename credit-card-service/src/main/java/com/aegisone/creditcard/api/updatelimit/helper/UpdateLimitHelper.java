package com.aegisone.creditcard.api.updatelimit.helper;

import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitRequest;
import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitResponse;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.exception.InvalidCardStatusException;
import com.aegisone.creditcard.common.exception.InvalidLimitException;
import com.aegisone.creditcard.common.util.CardMetricsUtil;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class UpdateLimitHelper {

    public void validateAndApplyLimits(CreditCard card, UpdateLimitRequest request) {
        if (card.getStatus() == CardStatus.BLOCKED || card.getStatus() == CardStatus.CLOSED) {
            throw new InvalidCardStatusException(CreditCardConstants.MSG_LIMIT_UPDATE_BLOCKED_CLOSED);
        }
        if (request.getCreditLimit() == null && request.getDailySpendingLimit() == null) {
            throw new InvalidLimitException("At least one of creditLimit or dailySpendingLimit must be provided.");
        }

        BigDecimal newCreditLimit = card.getCreditLimit();
        if (request.getCreditLimit() != null) {
            newCreditLimit = request.getCreditLimit().setScale(2, RoundingMode.HALF_UP);
            if (newCreditLimit.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidLimitException("creditLimit must be greater than zero.");
            }
            if (newCreditLimit.compareTo(card.getOutstandingBalance()) < 0) {
                throw new InvalidLimitException("creditLimit cannot be less than outstandingBalance.");
            }
        }

        BigDecimal newDailyLimit = card.getDailySpendingLimit();
        if (request.getDailySpendingLimit() != null) {
            newDailyLimit = request.getDailySpendingLimit().setScale(2, RoundingMode.HALF_UP);
            if (newDailyLimit.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidLimitException("dailySpendingLimit must be greater than zero.");
            }
        }

        if (newDailyLimit.compareTo(newCreditLimit) > 0) {
            throw new InvalidLimitException("dailySpendingLimit cannot exceed creditLimit.");
        }

        card.setCreditLimit(newCreditLimit);
        card.setAvailableLimit(newCreditLimit.subtract(card.getOutstandingBalance()).setScale(2, RoundingMode.HALF_UP));
        card.setDailySpendingLimit(newDailyLimit);
    }

    public UpdateLimitResponse toResponse(CreditCard card) {
        return UpdateLimitResponse.builder()
                .cardId(card.getId())
                .creditLimit(card.getCreditLimit())
                .availableLimit(card.getAvailableLimit())
                .outstandingBalance(card.getOutstandingBalance())
                .dailySpendingLimit(card.getDailySpendingLimit())
                .creditUtilizationPercent(
                        CardMetricsUtil.calculateUtilizationPercent(card.getOutstandingBalance(), card.getCreditLimit()))
                .updatedAt(card.getUpdatedAt())
                .build();
    }
}
