package com.aegisone.creditcard.api.getlimit.helper;

import com.aegisone.creditcard.api.getlimit.dto.CardLimitResponse;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.util.CardMetricsUtil;
import org.springframework.stereotype.Component;

@Component
public class GetLimitHelper {

    public CardLimitResponse toResponse(CreditCard card) {
        return CardLimitResponse.builder()
                .cardId(card.getId())
                .creditLimit(card.getCreditLimit())
                .availableLimit(card.getAvailableLimit())
                .outstandingBalance(card.getOutstandingBalance())
                .dailySpendingLimit(card.getDailySpendingLimit())
                .creditUtilizationPercent(
                        CardMetricsUtil.calculateUtilizationPercent(card.getOutstandingBalance(), card.getCreditLimit()))
                .build();
    }
}
