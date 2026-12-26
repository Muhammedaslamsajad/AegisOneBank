package com.aegisone.insurance.api.getpolicy.service.impl;

import com.aegisone.insurance.api.getpolicy.helper.GetPolicyHelper;
import com.aegisone.insurance.common.exception.PolicyNotFoundException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetPolicyServiceImplTest {

    @Mock
    private InsurancePolicyRepository insurancePolicyRepository;

    private GetPolicyServiceImpl getPolicyService;

    @BeforeEach
    void setUp() {
        getPolicyService = new GetPolicyServiceImpl(insurancePolicyRepository, new GetPolicyHelper());
    }

    @Test
    void getPolicyById_NotFound_ThrowsPolicyNotFoundException() {
        UUID policyId = UUID.randomUUID();
        when(insurancePolicyRepository.findById(policyId)).thenReturn(Optional.empty());

        assertThrows(PolicyNotFoundException.class, () -> getPolicyService.getPolicyById(policyId));
    }
}
