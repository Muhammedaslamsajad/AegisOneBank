package com.aegisone.insurance.api.cancelpolicy.service;

import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyRequest;
import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyResponse;

import java.util.UUID;

public interface CancelPolicyService {

    CancelPolicyResponse cancelPolicy(UUID policyId, CancelPolicyRequest request);
}
