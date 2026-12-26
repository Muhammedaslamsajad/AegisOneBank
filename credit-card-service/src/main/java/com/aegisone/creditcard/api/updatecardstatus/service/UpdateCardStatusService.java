package com.aegisone.creditcard.api.updatecardstatus.service;

import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusRequest;
import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusResponse;

import java.util.UUID;

public interface UpdateCardStatusService {

    UpdateCardStatusResponse updateCardStatus(UUID cardId, UpdateCardStatusRequest request);
}
