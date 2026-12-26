package com.aegisone.corebanking.api.getaccount.controller;

import com.aegisone.corebanking.api.getaccount.dto.AccountResponse;
import com.aegisone.corebanking.api.getaccount.service.GetAccountService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(AccountConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class GetAccountController {

    private final GetAccountService getAccountService;

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(getAccountService.getAccountById(accountId));
    }
}
