package com.aegisone.corebanking.api.withdrawmoney.controller;

import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyRequest;
import com.aegisone.corebanking.api.withdrawmoney.dto.WithdrawMoneyResponse;
import com.aegisone.corebanking.api.withdrawmoney.service.WithdrawMoneyService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(AccountConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class WithdrawMoneyController {

    private final WithdrawMoneyService withdrawMoneyService;

    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<WithdrawMoneyResponse> withdrawMoney(
            @PathVariable UUID accountId,
            @Valid @RequestBody WithdrawMoneyRequest request) {
        return ResponseEntity.ok(withdrawMoneyService.withdrawMoney(accountId, request));
    }
}
