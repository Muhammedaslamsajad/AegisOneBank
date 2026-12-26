package com.aegisone.creditcard.api.updatelimit.service;

import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitRequest;
import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitResponse;

import java.util.UUID;

public interface UpdateLimitService {

    UpdateLimitResponse updateLimit(UUID cardId, UpdateLimitRequest request);
}
