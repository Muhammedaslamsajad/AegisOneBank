package com.aegisone.corebanking.api.updateaccountstatus.helper;

import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusResponse;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.exception.InvalidAccountStatusException;
import org.springframework.stereotype.Component;

@Component
public class UpdateAccountStatusHelper {

    public void validateTransition(AccountStatus currentStatus, AccountStatus targetStatus) {
        if (currentStatus == AccountStatus.CLOSED) {
            throw new InvalidAccountStatusException(AccountConstants.MSG_ACCOUNT_CLOSED_CANNOT_UPDATE);
        }
        if (currentStatus == targetStatus) {
            throw new InvalidAccountStatusException("Account is already in status: " + targetStatus);
        }
    }

    public UpdateAccountStatusResponse toResponse(Account account) {
        return UpdateAccountStatusResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .customerId(account.getCustomerId())
                .accountHolderName(account.getAccountHolderName())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
