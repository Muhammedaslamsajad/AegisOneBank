package com.aegisone.creditcard.api.getlimit.service;

import com.aegisone.creditcard.api.getlimit.dto.CardLimitResponse;

import java.util.UUID;

public interface GetLimitService {

    CardLimitResponse getLimit(UUID cardId);
}
