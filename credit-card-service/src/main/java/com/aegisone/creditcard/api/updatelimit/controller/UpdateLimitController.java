package com.aegisone.creditcard.api.updatelimit.controller;

import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitRequest;
import com.aegisone.creditcard.api.updatelimit.dto.UpdateLimitResponse;
import com.aegisone.creditcard.api.updatelimit.service.UpdateLimitService;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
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
@RequestMapping(CreditCardConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class UpdateLimitController {

    private final UpdateLimitService updateLimitService;

    @PatchMapping("/{cardId}/limit")
    public ResponseEntity<UpdateLimitResponse> updateLimit(
            @PathVariable UUID cardId,
            @Valid @RequestBody UpdateLimitRequest request) {
        return ResponseEntity.ok(updateLimitService.updateLimit(cardId, request));
    }
}
