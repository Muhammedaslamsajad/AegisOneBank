package com.aegisone.creditcard.api.listcards.helper;

import com.aegisone.creditcard.api.listcards.dto.CardSummaryResponse;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.util.CardMetricsUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ListCardsHelper {

    public List<CardSummaryResponse> toResponseList(List<CreditCard> cards) {
        return cards.stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    private CardSummaryResponse toSummaryResponse(CreditCard card) {
        return CardSummaryResponse.builder()
                .id(card.getId())
                .maskedCardNumber(card.getMaskedCardNumber())
                .lastFourDigits(card.getLastFourDigits())
                .cardToken(card.getCardToken())
                .cardNetwork(card.getCardNetwork())
                .cardType(card.getCardType())
                .accountId(card.getAccountId())
                .customerId(card.getCustomerId())
                .status(card.getStatus())
                .creditLimit(card.getCreditLimit())
                .availableLimit(card.getAvailableLimit())
                .outstandingBalance(card.getOutstandingBalance())
                .creditUtilizationPercent(
                        CardMetricsUtil.calculateUtilizationPercent(card.getOutstandingBalance(), card.getCreditLimit()))
                .createdAt(card.getCreatedAt())
                .build();
    }
}
