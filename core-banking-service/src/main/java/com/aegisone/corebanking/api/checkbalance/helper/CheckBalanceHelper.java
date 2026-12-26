package com.aegisone.corebanking.api.checkbalance.helper;

import com.aegisone.corebanking.api.checkbalance.dto.CheckBalanceResponse;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.exception.InvalidAccountStatusException;
import org.springframework.stereotype.Component;

@Component
public class CheckBalanceHelper {

    public void validateActiveAccount(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountStatusException(AccountConstants.MSG_ACCOUNT_NOT_ACTIVE + account.getStatus());
        }
    }

    public CheckBalanceResponse toResponse(Account account) {
        return CheckBalanceResponse.builder()
                .accountId(account.getId())
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .build();
    }
}
