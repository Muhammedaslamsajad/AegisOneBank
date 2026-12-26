package com.aegisone.insurance.api.createpolicy.service;

import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyRequest;
import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyResponse;

public interface CreatePolicyService {

    CreatePolicyResponse createPolicy(CreatePolicyRequest request);
}
