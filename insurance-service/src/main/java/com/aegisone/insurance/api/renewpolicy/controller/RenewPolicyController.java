package com.aegisone.insurance.api.renewpolicy.controller;

import com.aegisone.insurance.api.renewpolicy.dto.RenewPolicyResponse;
import com.aegisone.insurance.api.renewpolicy.service.RenewPolicyService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(InsuranceConstants.POLICIES_API_PATH)
@RequiredArgsConstructor
public class RenewPolicyController {

    private final RenewPolicyService renewPolicyService;

    @PostMapping("/{policyId}/renew")
    public ResponseEntity<RenewPolicyResponse> renewPolicy(@PathVariable UUID policyId) {
        return ResponseEntity.ok(renewPolicyService.renewPolicy(policyId));
    }
}
