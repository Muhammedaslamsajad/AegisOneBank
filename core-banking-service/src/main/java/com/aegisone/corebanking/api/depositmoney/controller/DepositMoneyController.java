package com.aegisone.corebanking.api.depositmoney.controller;

import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyRequest;
import com.aegisone.corebanking.api.depositmoney.dto.DepositMoneyResponse;
import com.aegisone.corebanking.api.depositmoney.service.DepositMoneyService;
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
public class DepositMoneyController {

    private final DepositMoneyService depositMoneyService;

    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<DepositMoneyResponse> depositMoney(
            @PathVariable UUID accountId,
            @Valid @RequestBody DepositMoneyRequest request) {
        return ResponseEntity.ok(depositMoneyService.depositMoney(accountId, request));
    }
}
