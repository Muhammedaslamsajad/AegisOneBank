package com.aegisone.corebanking.api.listaccounts.controller;

import com.aegisone.corebanking.api.listaccounts.dto.AccountSummaryResponse;
import com.aegisone.corebanking.api.listaccounts.service.ListAccountsService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(AccountConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class ListAccountsController {

    private final ListAccountsService listAccountsService;

    @GetMapping
    public ResponseEntity<List<AccountSummaryResponse>> listAccounts(
            @RequestParam(required = false) String customerId) {
        return ResponseEntity.ok(listAccountsService.listAccounts(customerId));
    }
}
