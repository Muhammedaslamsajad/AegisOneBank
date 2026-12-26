package com.aegisone.corebanking.api.transferfunds.service;

import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsRequest;
import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsResponse;

public interface TransferFundsService {

    TransferFundsResponse transferFunds(TransferFundsRequest request);
}
