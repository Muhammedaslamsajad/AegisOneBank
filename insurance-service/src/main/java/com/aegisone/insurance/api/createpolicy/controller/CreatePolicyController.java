package com.aegisone.insurance.api.createpolicy.controller;

import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyRequest;
import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyResponse;
import com.aegisone.insurance.api.createpolicy.service.CreatePolicyService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(InsuranceConstants.POLICIES_API_PATH)
@RequiredArgsConstructor
public class CreatePolicyController {

    private final CreatePolicyService createPolicyService;

    @PostMapping
    public ResponseEntity<CreatePolicyResponse> createPolicy(@Valid @RequestBody CreatePolicyRequest request) {
        CreatePolicyResponse response = createPolicyService.createPolicy(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
