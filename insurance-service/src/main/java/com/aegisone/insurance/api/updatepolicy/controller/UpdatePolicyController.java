package com.aegisone.insurance.api.updatepolicy.controller;

import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyRequest;
import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyResponse;
import com.aegisone.insurance.api.updatepolicy.service.UpdatePolicyService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(InsuranceConstants.POLICIES_API_PATH)
@RequiredArgsConstructor
public class UpdatePolicyController {

    private final UpdatePolicyService updatePolicyService;

    @PatchMapping("/{policyId}")
    public ResponseEntity<UpdatePolicyResponse> updatePolicy(
            @PathVariable UUID policyId,
            @Valid @RequestBody UpdatePolicyRequest request) {
        return ResponseEntity.ok(updatePolicyService.updatePolicy(policyId, request));
    }
}
