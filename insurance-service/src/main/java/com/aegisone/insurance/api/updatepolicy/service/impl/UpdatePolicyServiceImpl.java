package com.aegisone.insurance.api.updatepolicy.service.impl;

import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyRequest;
import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyResponse;
import com.aegisone.insurance.api.updatepolicy.helper.UpdatePolicyHelper;
import com.aegisone.insurance.api.updatepolicy.service.UpdatePolicyService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.event.InsuranceEventProducer;
import com.aegisone.insurance.common.event.InsuranceEventType;
import com.aegisone.insurance.common.exception.PolicyNotFoundException;
import com.aegisone.insurance.common.exception.ProductNotFoundException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdatePolicyServiceImpl implements UpdatePolicyService {

    private final InsurancePolicyRepository insurancePolicyRepository;
    private final InsuranceProductRepository insuranceProductRepository;
    private final UpdatePolicyHelper updatePolicyHelper;
    private final InsuranceEventProducer insuranceEventProducer;

    @Override
    @Transactional
    public UpdatePolicyResponse updatePolicy(UUID policyId, UpdatePolicyRequest request) {
        InsurancePolicy policy = insurancePolicyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(InsuranceConstants.MSG_POLICY_NOT_FOUND + policyId));

        InsuranceProduct product = insuranceProductRepository.findById(policy.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        InsuranceConstants.MSG_PRODUCT_NOT_FOUND + policy.getProductId()));

        updatePolicyHelper.validateAndApplyUpdates(policy, product, request);
        InsurancePolicy updatedPolicy = insurancePolicyRepository.save(policy);

        insuranceEventProducer.publishPolicyEvent(InsuranceEventType.POLICY_UPDATED, updatedPolicy);
        return updatePolicyHelper.toResponse(updatedPolicy);
    }
}
