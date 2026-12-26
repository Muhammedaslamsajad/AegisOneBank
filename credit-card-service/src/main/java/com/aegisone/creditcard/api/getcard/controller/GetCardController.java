package com.aegisone.creditcard.api.getcard.controller;

import com.aegisone.creditcard.api.getcard.dto.CreditCardResponse;
import com.aegisone.creditcard.api.getcard.service.GetCardService;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(CreditCardConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class GetCardController {

    private final GetCardService getCardService;

    @GetMapping("/{cardId}")
    public ResponseEntity<CreditCardResponse> getCard(@PathVariable UUID cardId) {
        return ResponseEntity.ok(getCardService.getCardById(cardId));
    }
}
