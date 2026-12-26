package com.aegisone.insurance.api.getpolicy.service;

import com.aegisone.insurance.api.getpolicy.dto.InsurancePolicyResponse;

import java.util.UUID;

public interface GetPolicyService {

    InsurancePolicyResponse getPolicyById(UUID policyId);
}
