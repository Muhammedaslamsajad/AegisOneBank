package com.aegisone.corebanking.api.checkbalance.service.impl;

import com.aegisone.corebanking.api.checkbalance.dto.CheckBalanceResponse;
import com.aegisone.corebanking.api.checkbalance.helper.CheckBalanceHelper;
import com.aegisone.corebanking.api.checkbalance.service.CheckBalanceService;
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
public class CheckBalanceServiceImpl implements CheckBalanceService {

    private final AccountRepository accountRepository;
    private final CheckBalanceHelper checkBalanceHelper;

    @Override
    @Transactional(readOnly = true)
    public CheckBalanceResponse checkBalance(UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(AccountConstants.MSG_ACCOUNT_NOT_FOUND + accountId));

        checkBalanceHelper.validateActiveAccount(account);
        return checkBalanceHelper.toResponse(account);
    }
}
