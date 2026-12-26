package com.aegisone.corebanking.api.listaccounts.service;

import com.aegisone.corebanking.api.listaccounts.dto.AccountSummaryResponse;

import java.util.List;

public interface ListAccountsService {

    List<AccountSummaryResponse> listAccounts(String customerId);
}
