package com.aegisone.corebanking.api.transferfunds.controller;

import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsRequest;
import com.aegisone.corebanking.api.transferfunds.dto.TransferFundsResponse;
import com.aegisone.corebanking.api.transferfunds.service.TransferFundsService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AccountConstants.TRANSACTIONS_API_PATH)
@RequiredArgsConstructor
public class TransferFundsController {

    private final TransferFundsService transferFundsService;

    @PostMapping("/transfer")
    public ResponseEntity<TransferFundsResponse> transferFunds(@Valid @RequestBody TransferFundsRequest request) {
        return ResponseEntity.ok(transferFundsService.transferFunds(request));
    }
}
