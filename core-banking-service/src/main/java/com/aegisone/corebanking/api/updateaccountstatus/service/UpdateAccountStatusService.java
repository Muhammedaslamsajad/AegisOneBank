package com.aegisone.corebanking.api.updateaccountstatus.service;

import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusRequest;
import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusResponse;

import java.util.UUID;

public interface UpdateAccountStatusService {

    UpdateAccountStatusResponse updateAccountStatus(UUID accountId, UpdateAccountStatusRequest request);
}
