package com.aegisone.insurance.api.listpolicies.service.impl;

import com.aegisone.insurance.api.listpolicies.dto.PolicySummaryResponse;
import com.aegisone.insurance.api.listpolicies.helper.ListPoliciesHelper;
import com.aegisone.insurance.api.listpolicies.service.ListPoliciesService;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListPoliciesServiceImpl implements ListPoliciesService {

    private final InsurancePolicyRepository insurancePolicyRepository;
    private final ListPoliciesHelper listPoliciesHelper;

    @Override
    @Transactional(readOnly = true)
    public List<PolicySummaryResponse> listPolicies(String customerId, UUID accountId, PolicyStatus status) {
        String normalizedCustomerId = (customerId != null && !customerId.isBlank()) ? customerId.trim() : null;
        List<InsurancePolicy> policies = insurancePolicyRepository.findByFilters(
                normalizedCustomerId, accountId, status);
        return listPoliciesHelper.toResponseList(policies);
    }
}
