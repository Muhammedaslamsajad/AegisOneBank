package com.aegisone.corebanking.api.getaccount.helper;

import com.aegisone.corebanking.api.getaccount.dto.AccountResponse;
import com.aegisone.corebanking.common.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class GetAccountHelper {

    public AccountResponse toResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .customerId(account.getCustomerId())
                .accountHolderName(account.getAccountHolderName())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
