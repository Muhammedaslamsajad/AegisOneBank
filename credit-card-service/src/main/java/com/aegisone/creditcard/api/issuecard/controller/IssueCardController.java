package com.aegisone.creditcard.api.issuecard.controller;

import com.aegisone.creditcard.api.issuecard.dto.IssueCardRequest;
import com.aegisone.creditcard.api.issuecard.dto.IssueCardResponse;
import com.aegisone.creditcard.api.issuecard.service.IssueCardService;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(CreditCardConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class IssueCardController {

    private final IssueCardService issueCardService;

    @PostMapping
    public ResponseEntity<IssueCardResponse> issueCard(@Valid @RequestBody IssueCardRequest request) {
        IssueCardResponse response = issueCardService.issueCard(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
