package com.aegisone.insurance.api.cancelpolicy.controller;

import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyRequest;
import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyResponse;
import com.aegisone.insurance.api.cancelpolicy.service.CancelPolicyService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(InsuranceConstants.POLICIES_API_PATH)
@RequiredArgsConstructor
public class CancelPolicyController {

    private final CancelPolicyService cancelPolicyService;

    @PostMapping("/{policyId}/cancel")
    public ResponseEntity<CancelPolicyResponse> cancelPolicy(
            @PathVariable UUID policyId,
            @Valid @RequestBody(required = false) CancelPolicyRequest request) {
        return ResponseEntity.ok(cancelPolicyService.cancelPolicy(policyId, request));
    }
}
