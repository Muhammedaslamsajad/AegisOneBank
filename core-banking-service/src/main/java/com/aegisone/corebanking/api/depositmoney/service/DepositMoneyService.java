package com.aegisone.corebanking.api.depositmoney.service;

import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyRequest;
import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyResponse;

import java.util.UUID;

public interface DepositMoneyService {

    DepositMoneyResponse depositMoney(UUID accountId, DepositMoneyRequest request);
}
