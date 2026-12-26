package com.aegisone.insurance.api.createpolicy.service.impl;

import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyRequest;
import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyResponse;
import com.aegisone.insurance.api.createpolicy.helper.CreatePolicyHelper;
import com.aegisone.insurance.api.createpolicy.service.CreatePolicyService;
import com.aegisone.insurance.common.client.CoreBankingAccountResponse;
import com.aegisone.insurance.common.client.CoreBankingClient;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.event.InsuranceEventProducer;
import com.aegisone.insurance.common.event.InsuranceEventType;
import com.aegisone.insurance.common.exception.ProductNotFoundException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreatePolicyServiceImpl implements CreatePolicyService {

    private final InsurancePolicyRepository insurancePolicyRepository;
    private final InsuranceProductRepository insuranceProductRepository;
    private final CoreBankingClient coreBankingClient;
    private final CreatePolicyHelper createPolicyHelper;
    private final InsuranceEventProducer insuranceEventProducer;

    @Override
    @Transactional
    public CreatePolicyResponse createPolicy(CreatePolicyRequest request) {
        CoreBankingAccountResponse account = coreBankingClient.getAccount(request.getAccountId());
        createPolicyHelper.validateLinkedAccount(account, request.getCustomerId());

        InsuranceProduct product = insuranceProductRepository.findById(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        InsuranceConstants.MSG_PRODUCT_NOT_FOUND + request.getProductId()));
        createPolicyHelper.validateProductActive(product);

        String policyNumber = generateUniquePolicyNumber();
        InsurancePolicy policy = createPolicyHelper.toEntity(request, product, policyNumber);
        InsurancePolicy savedPolicy = insurancePolicyRepository.save(policy);

        insuranceEventProducer.publishPolicyEvent(InsuranceEventType.POLICY_CREATED, savedPolicy);
        return createPolicyHelper.toResponse(savedPolicy);
    }

    private String generateUniquePolicyNumber() {
        String candidate;
        do {
            candidate = createPolicyHelper.generatePolicyNumber();
        } while (insurancePolicyRepository.existsByPolicyNumber(candidate));
        return candidate;
    }
}
