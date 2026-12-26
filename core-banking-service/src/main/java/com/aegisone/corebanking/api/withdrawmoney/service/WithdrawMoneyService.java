package com.aegisone.corebanking.api.withdrawmoney.service;

import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyRequest;
import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyResponse;

import java.util.UUID;

public interface WithdrawMoneyService {

    WithdrawMoneyResponse withdrawMoney(UUID accountId, WithdrawMoneyRequest request);
}
