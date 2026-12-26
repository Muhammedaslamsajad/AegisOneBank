package com.aegisone.corebanking.api.getaccount.service;

import com.aegisone.corebanking.api.getaccount.dto.AccountResponse;

import java.util.UUID;

public interface GetAccountService {

    AccountResponse getAccountById(UUID accountId);
}
