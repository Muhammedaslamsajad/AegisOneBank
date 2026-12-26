package com.aegisone.insurance.api.updatepolicy.service.impl;

import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyRequest;
import com.aegisone.insurance.api.updatepolicy.dto.UpdatePolicyResponse;
import com.aegisone.insurance.api.updatepolicy.helper.UpdatePolicyHelper;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.entity.PaymentFrequency;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.event.InsuranceEventProducer;
import com.aegisone.insurance.common.event.InsuranceEventType;
import com.aegisone.insurance.common.exception.InvalidCoverageException;
import com.aegisone.insurance.common.exception.InvalidPolicyStatusException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdatePolicyServiceImplTest {

    @Mock
    private InsurancePolicyRepository insurancePolicyRepository;
    @Mock
    private InsuranceProductRepository insuranceProductRepository;
    @Mock
    private InsuranceEventProducer insuranceEventProducer;

    private UpdatePolicyServiceImpl updatePolicyService;

    @BeforeEach
    void setUp() {
        updatePolicyService = new UpdatePolicyServiceImpl(
                insurancePolicyRepository,
                insuranceProductRepository,
                new UpdatePolicyHelper(),
                insuranceEventProducer
        );
    }

    @Test
    void updatePolicy_ActivePolicy_RecalculatesPremiumAndPublishesEvent() {
        UUID policyId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        InsurancePolicy policy = InsurancePolicy.builder()
                .id(policyId)
                .productId(productId)
                .status(PolicyStatus.ACTIVE)
                .coverageAmount(new BigDecimal("100000.00"))
                .deductibleAmount(new BigDecimal("1000.00"))
                .paymentFrequency(PaymentFrequency.ANNUAL)
                .autoRenew(true)
                .build();

        InsuranceProduct product = InsuranceProduct.builder()
                .id(productId)
                .minCoverageAmount(new BigDecimal("10000.00"))
                .maxCoverageAmount(new BigDecimal("500000.00"))
                .minDeductible(new BigDecimal("250.00"))
                .maxDeductible(new BigDecimal("10000.00"))
                .baseAnnualRate(new BigDecimal("0.0400"))
                .build();

        when(insurancePolicyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(insuranceProductRepository.findById(productId)).thenReturn(Optional.of(product));
        when(insurancePolicyRepository.save(any(InsurancePolicy.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdatePolicyRequest request = UpdatePolicyRequest.builder()
                .coverageAmount(new BigDecimal("200000.00"))
                .paymentFrequency(PaymentFrequency.QUARTERLY)
                .build();

        UpdatePolicyResponse response = updatePolicyService.updatePolicy(policyId, request);

        // baseAnnual = 200000 * 0.04 = 8000; discount = 1000 * 0.15 = 150 -> adjusted = 7850 / 4 = 1962.50
        assertEquals(new BigDecimal("1962.50"), response.getCalculatedPremium());
        verify(insuranceEventProducer).publishPolicyEvent(eq(InsuranceEventType.POLICY_UPDATED), eq(policy));
    }

    @Test
    void updatePolicy_CancelledPolicy_ThrowsInvalidPolicyStatusException() {
        UUID policyId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        InsurancePolicy policy = InsurancePolicy.builder()
                .id(policyId)
                .productId(productId)
                .status(PolicyStatus.CANCELLED)
                .build();
        InsuranceProduct product = InsuranceProduct.builder().id(productId).build();

        when(insurancePolicyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(insuranceProductRepository.findById(productId)).thenReturn(Optional.of(product));

        UpdatePolicyRequest request = UpdatePolicyRequest.builder()
                .autoRenew(false)
                .build();

        assertThrows(InvalidPolicyStatusException.class, () -> updatePolicyService.updatePolicy(policyId, request));
        verify(insurancePolicyRepository, never()).save(any());
    }

    @Test
    void updatePolicy_CoverageOutOfBounds_ThrowsInvalidCoverageException() {
        UUID policyId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        InsurancePolicy policy = InsurancePolicy.builder()
                .id(policyId)
                .productId(productId)
                .status(PolicyStatus.ACTIVE)
                .coverageAmount(new BigDecimal("100000.00"))
                .deductibleAmount(new BigDecimal("1000.00"))
                .paymentFrequency(PaymentFrequency.ANNUAL)
                .build();

        InsuranceProduct product = InsuranceProduct.builder()
                .id(productId)
                .minCoverageAmount(new BigDecimal("10000.00"))
                .maxCoverageAmount(new BigDecimal("500000.00"))
                .minDeductible(new BigDecimal("250.00"))
                .maxDeductible(new BigDecimal("10000.00"))
                .baseAnnualRate(new BigDecimal("0.0400"))
                .build();

        when(insurancePolicyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(insuranceProductRepository.findById(productId)).thenReturn(Optional.of(product));

        UpdatePolicyRequest request = UpdatePolicyRequest.builder()
                .coverageAmount(new BigDecimal("999999.00"))
                .build();

        assertThrows(InvalidCoverageException.class, () -> updatePolicyService.updatePolicy(policyId, request));
        verify(insurancePolicyRepository, never()).save(any());
    }
}
