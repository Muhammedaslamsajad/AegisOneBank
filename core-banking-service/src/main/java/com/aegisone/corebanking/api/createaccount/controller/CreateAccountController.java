package com.aegisone.corebanking.api.createaccount.controller;

import com.aegisone.corebanking.api.createaccount.dto.CreateAccountRequest;
import com.aegisone.corebanking.api.createaccount.dto.CreateAccountResponse;
import com.aegisone.corebanking.api.createaccount.service.CreateAccountService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AccountConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class CreateAccountController {

    private final CreateAccountService createAccountService;

    @PostMapping
    public ResponseEntity<CreateAccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        CreateAccountResponse response = createAccountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
