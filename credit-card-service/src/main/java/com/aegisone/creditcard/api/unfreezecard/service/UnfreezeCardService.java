package com.aegisone.creditcard.api.unfreezecard.service;

import com.aegisone.creditcard.api.unfreezecard.dto.UnfreezeCardResponse;

import java.util.UUID;

public interface UnfreezeCardService {

    UnfreezeCardResponse unfreezeCard(UUID cardId);
}
