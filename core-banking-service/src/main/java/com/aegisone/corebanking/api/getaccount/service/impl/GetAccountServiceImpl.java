package com.aegisone.corebanking.api.getaccount.service.impl;

import com.aegisone.corebanking.api.getaccount.dto.AccountResponse;
import com.aegisone.corebanking.api.getaccount.helper.GetAccountHelper;
import com.aegisone.corebanking.api.getaccount.service.GetAccountService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.exception.AccountNotFoundException;
import com.aegisone.corebanking.common.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetAccountServiceImpl implements GetAccountService {

    private final AccountRepository accountRepository;
    private final GetAccountHelper getAccountHelper;

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(AccountConstants.MSG_ACCOUNT_NOT_FOUND + accountId));
        return getAccountHelper.toResponse(account);
    }
}
