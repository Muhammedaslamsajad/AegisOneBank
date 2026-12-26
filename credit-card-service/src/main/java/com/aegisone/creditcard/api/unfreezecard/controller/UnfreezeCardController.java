package com.aegisone.creditcard.api.unfreezecard.controller;

import com.aegisone.creditcard.api.unfreezecard.dto.UnfreezeCardResponse;
import com.aegisone.creditcard.api.unfreezecard.service.UnfreezeCardService;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(CreditCardConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class UnfreezeCardController {

    private final UnfreezeCardService unfreezeCardService;

    @PostMapping("/{cardId}/unfreeze")
    public ResponseEntity<UnfreezeCardResponse> unfreezeCard(@PathVariable UUID cardId) {
        return ResponseEntity.ok(unfreezeCardService.unfreezeCard(cardId));
    }
}
