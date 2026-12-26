package com.aegisone.corebanking.api.updateaccountstatus.service.impl;

import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusRequest;
import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusResponse;
import com.aegisone.corebanking.api.updateaccountstatus.helper.UpdateAccountStatusHelper;
import com.aegisone.corebanking.api.updateaccountstatus.service.UpdateAccountStatusService;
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
public class UpdateAccountStatusServiceImpl implements UpdateAccountStatusService {

    private final AccountRepository accountRepository;
    private final UpdateAccountStatusHelper updateAccountStatusHelper;

    @Override
    @Transactional
    public UpdateAccountStatusResponse updateAccountStatus(UUID accountId, UpdateAccountStatusRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(AccountConstants.MSG_ACCOUNT_NOT_FOUND + accountId));

        updateAccountStatusHelper.validateTransition(account.getStatus(), request.getStatus());
        account.setStatus(request.getStatus());
        Account updatedAccount = accountRepository.save(account);

        return updateAccountStatusHelper.toResponse(updatedAccount);
    }
}
