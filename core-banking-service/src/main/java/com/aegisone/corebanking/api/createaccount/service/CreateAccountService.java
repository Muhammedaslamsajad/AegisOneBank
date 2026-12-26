package com.aegisone.corebanking.api.createaccount.service;

import com.aegisone.corebanking.api.createaccount.dto.CreateAccountRequest;
import com.aegisone.corebanking.api.createaccount.dto.CreateAccountResponse;

public interface CreateAccountService {

    CreateAccountResponse createAccount(CreateAccountRequest request);
}
