package com.aegisone.insurance.api.cancelpolicy.service.impl;

import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyRequest;
import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyResponse;
import com.aegisone.insurance.api.cancelpolicy.helper.CancelPolicyHelper;
import com.aegisone.insurance.api.cancelpolicy.service.CancelPolicyService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.event.InsuranceEventProducer;
import com.aegisone.insurance.common.event.InsuranceEventType;
import com.aegisone.insurance.common.exception.PolicyNotFoundException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CancelPolicyServiceImpl implements CancelPolicyService {

    private final InsurancePolicyRepository insurancePolicyRepository;
    private final CancelPolicyHelper cancelPolicyHelper;
    private final InsuranceEventProducer insuranceEventProducer;

    @Override
    @Transactional
    public CancelPolicyResponse cancelPolicy(UUID policyId, CancelPolicyRequest request) {
        InsurancePolicy policy = insurancePolicyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(InsuranceConstants.MSG_POLICY_NOT_FOUND + policyId));

        cancelPolicyHelper.validateAndCancel(policy, request);
        InsurancePolicy cancelledPolicy = insurancePolicyRepository.save(policy);

        insuranceEventProducer.publishPolicyEvent(InsuranceEventType.POLICY_CANCELLED, cancelledPolicy);
        return cancelPolicyHelper.toResponse(cancelledPolicy);
    }
}
