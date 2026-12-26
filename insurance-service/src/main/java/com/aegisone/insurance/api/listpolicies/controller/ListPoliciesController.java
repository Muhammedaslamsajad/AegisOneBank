package com.aegisone.insurance.api.listpolicies.controller;

import com.aegisone.insurance.api.listpolicies.dto.PolicySummaryResponse;
import com.aegisone.insurance.api.listpolicies.service.ListPoliciesService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.PolicyStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(InsuranceConstants.POLICIES_API_PATH)
@RequiredArgsConstructor
public class ListPoliciesController {

    private final ListPoliciesService listPoliciesService;

    @GetMapping
    public ResponseEntity<List<PolicySummaryResponse>> listPolicies(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) PolicyStatus status) {
        return ResponseEntity.ok(listPoliciesService.listPolicies(customerId, accountId, status));
    }
}
