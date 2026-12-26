package com.aegisone.creditcard.api.listcards.controller;

import com.aegisone.creditcard.api.listcards.dto.CardSummaryResponse;
import com.aegisone.creditcard.api.listcards.service.ListCardsService;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(CreditCardConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class ListCardsController {

    private final ListCardsService listCardsService;

    @GetMapping
    public ResponseEntity<List<CardSummaryResponse>> listCards(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) UUID accountId) {
        return ResponseEntity.ok(listCardsService.listCards(customerId, accountId));
    }
}
