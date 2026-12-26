package com.aegisone.insurance.api.listpolicies.service.impl;

import com.aegisone.insurance.api.listpolicies.dto.PolicySummaryResponse;
import com.aegisone.insurance.api.listpolicies.helper.ListPoliciesHelper;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListPoliciesServiceImplTest {

    @Mock
    private InsurancePolicyRepository insurancePolicyRepository;

    private ListPoliciesServiceImpl listPoliciesService;

    @BeforeEach
    void setUp() {
        listPoliciesService = new ListPoliciesServiceImpl(insurancePolicyRepository, new ListPoliciesHelper());
    }

    @Test
    void listPolicies_WithFilters_DelegatesToRepository() {
        UUID accountId = UUID.randomUUID();
        InsurancePolicy policy = InsurancePolicy.builder()
                .id(UUID.randomUUID())
                .customerId("CUST-1001")
                .accountId(accountId)
                .status(PolicyStatus.ACTIVE)
                .build();

        when(insurancePolicyRepository.findByFilters("CUST-1001", accountId, PolicyStatus.ACTIVE))
                .thenReturn(List.of(policy));

        List<PolicySummaryResponse> result = listPoliciesService.listPolicies("CUST-1001", accountId, PolicyStatus.ACTIVE);

        assertEquals(1, result.size());
        verify(insurancePolicyRepository).findByFilters("CUST-1001", accountId, PolicyStatus.ACTIVE);
    }
}
