package com.aegisone.corebanking.api.checkbalance.service;

import com.aegisone.corebanking.api.checkbalance.dto.CheckBalanceResponse;

import java.util.UUID;

public interface CheckBalanceService {

    CheckBalanceResponse checkBalance(UUID accountId);
}
