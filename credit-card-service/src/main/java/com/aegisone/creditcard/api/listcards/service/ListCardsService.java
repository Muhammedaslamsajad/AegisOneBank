package com.aegisone.creditcard.api.listcards.service;

import com.aegisone.creditcard.api.listcards.dto.CardSummaryResponse;

import java.util.List;
import java.util.UUID;

public interface ListCardsService {

    List<CardSummaryResponse> listCards(String customerId, UUID accountId);
}
