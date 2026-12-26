package com.aegisone.corebanking.api.createaccount.service.impl;

import com.aegisone.corebanking.api.createaccount.dto.CreateAccountRequest;
import com.aegisone.corebanking.api.createaccount.dto.CreateAccountResponse;
import com.aegisone.corebanking.api.createaccount.helper.CreateAccountHelper;
import com.aegisone.corebanking.api.createaccount.service.CreateAccountService;
import com.aegisone.corebanking.common.entity.Account;
import com.aegisone.corebanking.common.event.AccountEventProducer;
import com.aegisone.corebanking.common.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateAccountServiceImpl implements CreateAccountService {

    private final AccountRepository accountRepository;
    private final CreateAccountHelper createAccountHelper;
    private final AccountEventProducer accountEventProducer;

    @Override
    @Transactional
    public CreateAccountResponse createAccount(CreateAccountRequest request) {
        String accountNumber = generateUniqueAccountNumber();
        Account account = createAccountHelper.toEntity(request, accountNumber);
        Account savedAccount = accountRepository.save(account);

        accountEventProducer.publishAccountCreated(createAccountHelper.toEvent(savedAccount));
        return createAccountHelper.toResponse(savedAccount);
    }

    private String generateUniqueAccountNumber() {
        String candidate;
        do {
            candidate = createAccountHelper.generateAccountNumber();
        } while (accountRepository.existsByAccountNumber(candidate));
        return candidate;
    }
}
