package com.aegisone.corebanking.api.createaccount.helper;

import com.aegisone.corebanking.api.createaccount.dto.CreateAccountRequest;
import com.aegisone.corebanking.api.createaccount.dto.CreateAccountResponse;
import com.aegisone.corebanking.common.constant.AccountConstants;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.entity.AccountStatus;
import com.aegisone.corebanking.common.event.AccountCreatedEvent;
import com.aegisone.corebanking.common.event.AccountEventType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.UUID;

@Component
public class CreateAccountHelper {

    private static final SecureRandom RANDOM = new SecureRandom();

    public String generateAccountNumber() {
        long number = 1000000000L + (Math.abs(RANDOM.nextLong()) % 9000000000L);
        return AccountConstants.ACCOUNT_NUMBER_PREFIX + number;
    }

    public Account toEntity(CreateAccountRequest request, String accountNumber) {
        BigDecimal initialBalance = request.getInitialDeposit() != null
                ? request.getInitialDeposit().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        String currency = request.getCurrency() != null
                ? request.getCurrency()
                : AccountConstants.DEFAULT_CURRENCY;

        return Account.builder()
                .accountNumber(accountNumber)
                .customerId(request.getCustomerId())
                .accountHolderName(request.getAccountHolderName())
                .accountType(request.getAccountType())
                .balance(initialBalance)
                .currency(currency)
                .status(AccountStatus.ACTIVE)
                .build();
    }

    public CreateAccountResponse toResponse(Account account) {
        return CreateAccountResponse.builder()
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

    public AccountCreatedEvent toEvent(Account account) {
        return AccountCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType(AccountEventType.ACCOUNT_CREATED)
                .accountId(account.getId())
                .accountNumber(account.getAccountNumber())
                .customerId(account.getCustomerId())
                .initialBalance(account.getBalance())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .timestamp(Instant.now())
                .build();
    }
}
