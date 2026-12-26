package com.aegisone.corebanking.api.transactionhistory.controller;

import com.aegisone.corebanking.api.transactionhistory.dto.TransactionHistoryResponse;
import com.aegisone.corebanking.api.transactionhistory.service.TransactionHistoryService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(AccountConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class TransactionHistoryController {

    private final TransactionHistoryService transactionHistoryService;

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<Page<TransactionHistoryResponse>> getTransactionHistory(
            @PathVariable UUID accountId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(transactionHistoryService.getTransactionHistory(accountId, pageable));
    }
}
