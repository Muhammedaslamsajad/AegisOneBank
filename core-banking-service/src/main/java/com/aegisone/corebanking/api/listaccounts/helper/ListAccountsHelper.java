package com.aegisone.corebanking.api.listaccounts.helper;

import com.aegisone.corebanking.api.listaccounts.dto.AccountSummaryResponse;
import com.aegisone.corebanking.common.entity.Account;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ListAccountsHelper {

    public List<AccountSummaryResponse> toResponseList(List<Account> accounts) {
        return accounts.stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    private AccountSummaryResponse toSummaryResponse(Account account) {
        return AccountSummaryResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .customerId(account.getCustomerId())
                .accountHolderName(account.getAccountHolderName())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
