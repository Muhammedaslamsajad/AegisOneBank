package com.aegisone.creditcard.api.freezecard.controller;

import com.aegisone.creditcard.api.freezecard.dto.FreezeCardResponse;
import com.aegisone.creditcard.api.freezecard.service.FreezeCardService;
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
public class FreezeCardController {

    private final FreezeCardService freezeCardService;

    @PostMapping("/{cardId}/freeze")
    public ResponseEntity<FreezeCardResponse> freezeCard(@PathVariable UUID cardId) {
        return ResponseEntity.ok(freezeCardService.freezeCard(cardId));
    }
}
