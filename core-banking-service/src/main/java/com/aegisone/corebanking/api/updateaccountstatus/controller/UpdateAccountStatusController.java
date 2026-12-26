package com.aegisone.corebanking.api.updateaccountstatus.controller;

import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusRequest;
import com.aegisone.corebanking.api.updateaccountstatus.dto.UpdateAccountStatusResponse;
import com.aegisone.corebanking.api.updateaccountstatus.service.UpdateAccountStatusService;
import com.aegisone.corebanking.common.constant.AccountConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(AccountConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class UpdateAccountStatusController {

    private final UpdateAccountStatusService updateAccountStatusService;

    @PatchMapping("/{accountId}/status")
    public ResponseEntity<UpdateAccountStatusResponse> updateAccountStatus(
            @PathVariable UUID accountId,
            @Valid @RequestBody UpdateAccountStatusRequest request) {
        return ResponseEntity.ok(updateAccountStatusService.updateAccountStatus(accountId, request));
    }
}
