package com.aegisone.creditcard.api.getlimit.controller;

import com.aegisone.creditcard.api.getlimit.dto.CardLimitResponse;
import com.aegisone.creditcard.api.getlimit.service.GetLimitService;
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
public class GetLimitController {

    private final GetLimitService getLimitService;

    @GetMapping("/{cardId}/limit")
    public ResponseEntity<CardLimitResponse> getLimit(@PathVariable UUID cardId) {
        return ResponseEntity.ok(getLimitService.getLimit(cardId));
    }
}
