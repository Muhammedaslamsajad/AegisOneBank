package com.aegisone.creditcard.api.getcard.service;

import com.aegisone.creditcard.api.getcard.dto.CreditCardResponse;

import java.util.UUID;

public interface GetCardService {

    CreditCardResponse getCardById(UUID cardId);
}
