package com.aegisone.corebanking.api.listaccounts.service.impl;

import com.aegisone.corebanking.api.listaccounts.dto.AccountSummaryResponse;
import com.aegisone.corebanking.api.listaccounts.helper.ListAccountsHelper;
import com.aegisone.corebanking.api.listaccounts.service.ListAccountsService;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListAccountsServiceImpl implements ListAccountsService {

    private final AccountRepository accountRepository;
    private final ListAccountsHelper listAccountsHelper;

    @Override
    @Transactional(readOnly = true)
    public List<AccountSummaryResponse> listAccounts(String customerId) {
        List<Account> accounts = (customerId != null && !customerId.isBlank())
                ? accountRepository.findByCustomerId(customerId.trim())
                : accountRepository.findAll();
        return listAccountsHelper.toResponseList(accounts);
    }
}
