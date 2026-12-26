package com.aegisone.creditcard.api.freezecard.service;

import com.aegisone.creditcard.api.freezecard.dto.FreezeCardResponse;

import java.util.UUID;

public interface FreezeCardService {

    FreezeCardResponse freezeCard(UUID cardId);
}
