package com.aegisone.corebanking.api.checkbalance.controller;

import com.aegisone.corebanking.api.checkbalance.dto.CheckBalanceResponse;
import com.aegisone.corebanking.api.checkbalance.service.CheckBalanceService;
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
public class CheckBalanceController {

    private final CheckBalanceService checkBalanceService;

    @GetMapping("/{accountId}/balance")
    public ResponseEntity<CheckBalanceResponse> checkBalance(@PathVariable UUID accountId) {
        return ResponseEntity.ok(checkBalanceService.checkBalance(accountId));
    }
}
