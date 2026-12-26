package com.aegisone.insurance.api.getpolicy.service.impl;

import com.aegisone.insurance.api.getpolicy.dto.InsurancePolicyResponse;
import com.aegisone.insurance.api.getpolicy.helper.GetPolicyHelper;
import com.aegisone.insurance.api.getpolicy.service.GetPolicyService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.exception.PolicyNotFoundException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetPolicyServiceImpl implements GetPolicyService {

    private final InsurancePolicyRepository insurancePolicyRepository;
    private final GetPolicyHelper getPolicyHelper;

    @Override
    @Transactional(readOnly = true)
    public InsurancePolicyResponse getPolicyById(UUID policyId) {
        InsurancePolicy policy = insurancePolicyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(InsuranceConstants.MSG_POLICY_NOT_FOUND + policyId));
        return getPolicyHelper.toResponse(policy);
    }
}
