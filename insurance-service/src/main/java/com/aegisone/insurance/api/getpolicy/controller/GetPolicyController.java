package com.aegisone.insurance.api.getpolicy.controller;

import com.aegisone.insurance.api.getpolicy.dto.InsurancePolicyResponse;
import com.aegisone.insurance.api.getpolicy.service.GetPolicyService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(InsuranceConstants.POLICIES_API_PATH)
@RequiredArgsConstructor
public class GetPolicyController {

    private final GetPolicyService getPolicyService;

    @GetMapping("/{policyId}")
    public ResponseEntity<InsurancePolicyResponse> getPolicy(@PathVariable UUID policyId) {
        return ResponseEntity.ok(getPolicyService.getPolicyById(policyId));
    }
}
