package com.aegisone.insurance.api.renewpolicy.service.impl;

import com.aegisone.insurance.api.renewpolicy.dto.RenewPolicyResponse;
import com.aegisone.insurance.api.renewpolicy.helper.RenewPolicyHelper;
import com.aegisone.insurance.api.renewpolicy.service.RenewPolicyService;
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
public class RenewPolicyServiceImpl implements RenewPolicyService {

    private final InsurancePolicyRepository insurancePolicyRepository;
    private final InsuranceProductRepository insuranceProductRepository;
    private final RenewPolicyHelper renewPolicyHelper;
    private final InsuranceEventProducer insuranceEventProducer;

    @Override
    @Transactional
    public RenewPolicyResponse renewPolicy(UUID policyId) {
        InsurancePolicy policy = insurancePolicyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(InsuranceConstants.MSG_POLICY_NOT_FOUND + policyId));

        InsuranceProduct product = insuranceProductRepository.findById(policy.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        InsuranceConstants.MSG_PRODUCT_NOT_FOUND + policy.getProductId()));

        renewPolicyHelper.validateAndRenew(policy, product);
        InsurancePolicy renewedPolicy = insurancePolicyRepository.save(policy);

        insuranceEventProducer.publishPolicyEvent(InsuranceEventType.POLICY_RENEWED, renewedPolicy);
        return renewPolicyHelper.toResponse(renewedPolicy);
    }
}
