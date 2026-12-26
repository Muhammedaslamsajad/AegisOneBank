package com.aegisone.insurance.api.cancelpolicy.service.impl;

import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyRequest;
import com.aegisone.insurance.api.cancelpolicy.dto.CancelPolicyResponse;
import com.aegisone.insurance.api.cancelpolicy.helper.CancelPolicyHelper;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.event.InsuranceEventProducer;
import com.aegisone.insurance.common.event.InsuranceEventType;
import com.aegisone.insurance.common.exception.InvalidPolicyStatusException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CancelPolicyServiceImplTest {

    @Mock
    private InsurancePolicyRepository insurancePolicyRepository;
    @Mock
    private InsuranceEventProducer insuranceEventProducer;

    private CancelPolicyServiceImpl cancelPolicyService;

    @BeforeEach
    void setUp() {
        cancelPolicyService = new CancelPolicyServiceImpl(
                insurancePolicyRepository,
                new CancelPolicyHelper(),
                insuranceEventProducer
        );
    }

    @Test
    void cancelPolicy_ActivePolicy_CancelsAndPublishesEvent() {
        UUID policyId = UUID.randomUUID();
        InsurancePolicy policy = InsurancePolicy.builder()
                .id(policyId)
                .policyNumber("POL-1234567890")
                .status(PolicyStatus.ACTIVE)
                .autoRenew(true)
                .build();

        when(insurancePolicyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(insurancePolicyRepository.save(any(InsurancePolicy.class))).thenAnswer(inv -> inv.getArgument(0));

        CancelPolicyResponse response = cancelPolicyService.cancelPolicy(
                policyId, new CancelPolicyRequest("Switched provider"));

        assertEquals(PolicyStatus.CANCELLED, response.getStatus());
        assertFalse(response.isAutoRenew());
        assertEquals("Switched provider", response.getCancellationReason());
        assertNotNull(response.getCancelledAt());
        verify(insuranceEventProducer).publishPolicyEvent(eq(InsuranceEventType.POLICY_CANCELLED), eq(policy));
    }

    @Test
    void cancelPolicy_AlreadyCancelled_ThrowsInvalidPolicyStatusException() {
        UUID policyId = UUID.randomUUID();
        InsurancePolicy policy = InsurancePolicy.builder()
                .id(policyId)
                .status(PolicyStatus.CANCELLED)
                .build();

        when(insurancePolicyRepository.findById(policyId)).thenReturn(Optional.of(policy));

        assertThrows(InvalidPolicyStatusException.class, () -> cancelPolicyService.cancelPolicy(policyId, null));
        verify(insurancePolicyRepository, never()).save(any());
    }

    @Test
    void cancelPolicy_ExpiredPolicy_ThrowsInvalidPolicyStatusException() {
        UUID policyId = UUID.randomUUID();
        InsurancePolicy policy = InsurancePolicy.builder()
                .id(policyId)
                .status(PolicyStatus.EXPIRED)
                .build();

        when(insurancePolicyRepository.findById(policyId)).thenReturn(Optional.of(policy));

        assertThrows(InvalidPolicyStatusException.class, () -> cancelPolicyService.cancelPolicy(policyId, null));
        verify(insurancePolicyRepository, never()).save(any());
    }
}
