package com.aegisone.insurance.api.updatepolicy.service;

import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyRequest;
import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyResponse;

import java.util.UUID;

public interface UpdatePolicyService {

    UpdatePolicyResponse updatePolicy(UUID policyId, UpdatePolicyRequest request);
}
