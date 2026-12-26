package com.aegisone.insurance.api.renewpolicy.service;

import com.aegisone.insurance.api.renewpolicy.dto.RenewPolicyResponse;

import java.util.UUID;

public interface RenewPolicyService {

    RenewPolicyResponse renewPolicy(UUID policyId);
}
