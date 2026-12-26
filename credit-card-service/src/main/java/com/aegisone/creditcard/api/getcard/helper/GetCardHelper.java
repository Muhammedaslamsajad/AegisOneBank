package com.aegisone.creditcard.api.getcard.helper;

import com.aegisone.creditcard.api.getcard.dto.CreditCardResponse;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.util.CardMetricsUtil;
import org.springframework.stereotype.Component;

@Component
public class GetCardHelper {

    public CreditCardResponse toResponse(CreditCard card) {
        return CreditCardResponse.builder()
                .id(card.getId())
                .maskedCardNumber(card.getMaskedCardNumber())
                .lastFourDigits(card.getLastFourDigits())
                .cardToken(card.getCardToken())
                .expiryMonth(card.getExpiryMonth())
                .expiryYear(card.getExpiryYear())
                .cardNetwork(card.getCardNetwork())
                .cardType(card.getCardType())
                .accountId(card.getAccountId())
                .customerId(card.getCustomerId())
                .status(card.getStatus())
                .creditLimit(card.getCreditLimit())
                .availableLimit(card.getAvailableLimit())
                .outstandingBalance(card.getOutstandingBalance())
                .dailySpendingLimit(card.getDailySpendingLimit())
                .creditUtilizationPercent(
                        CardMetricsUtil.calculateUtilizationPercent(card.getOutstandingBalance(), card.getCreditLimit()))
                .internationalUsageEnabled(card.isInternationalUsageEnabled())
                .contactlessEnabled(card.isContactlessEnabled())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }
}
