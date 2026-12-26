package com.aegisone.creditcard.api.updatecardstatus.controller;

import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusRequest;
import com.aegisone.creditcard.api.updatecardstatus.dto.UpdateCardStatusResponse;
import com.aegisone.creditcard.api.updatecardstatus.service.UpdateCardStatusService;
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
public class UpdateCardStatusController {

    private final UpdateCardStatusService updateCardStatusService;

    @PatchMapping("/{cardId}/status")
    public ResponseEntity<UpdateCardStatusResponse> updateCardStatus(
            @PathVariable UUID cardId,
            @Valid @RequestBody UpdateCardStatusRequest request) {
        return ResponseEntity.ok(updateCardStatusService.updateCardStatus(cardId, request));
    }
}
