package com.aegisone.insurance.api.renewpolicy.service.impl;

import com.aegisone.insurance.api.renewpolicy.dto.RenewPolicyResponse;
import com.aegisone.insurance.api.renewpolicy.helper.RenewPolicyHelper;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.entity.PaymentFrequency;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.event.InsuranceEventProducer;
import com.aegisone.insurance.common.event.InsuranceEventType;
import com.aegisone.insurance.common.exception.InvalidPolicyStatusException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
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
class RenewPolicyServiceImplTest {

    @Mock
    private InsurancePolicyRepository insurancePolicyRepository;
    @Mock
    private InsuranceProductRepository insuranceProductRepository;
    @Mock
    private InsuranceEventProducer insuranceEventProducer;

    private RenewPolicyServiceImpl renewPolicyService;

    @BeforeEach
    void setUp() {
        renewPolicyService = new RenewPolicyServiceImpl(
                insurancePolicyRepository,
                insuranceProductRepository,
                new RenewPolicyHelper(),
                insuranceEventProducer
        );
    }

    @Test
    void renewPolicy_ActivePolicy_ExtendsEndDateAndPublishesEvent() {
        UUID policyId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        LocalDate currentEnd = LocalDate.now().plusMonths(1);

        InsurancePolicy policy = InsurancePolicy.builder()
                .id(policyId)
                .productId(productId)
                .status(PolicyStatus.ACTIVE)
                .coverageAmount(new BigDecimal("100000.00"))
                .deductibleAmount(new BigDecimal("1000.00"))
                .paymentFrequency(PaymentFrequency.ANNUAL)
                .startDate(LocalDate.now().minusMonths(11))
                .endDate(currentEnd)
                .build();

        InsuranceProduct product = InsuranceProduct.builder()
                .id(productId)
                .baseAnnualRate(new BigDecimal("0.0400"))
                .termMonthsDefault(12)
                .build();

        when(insurancePolicyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(insuranceProductRepository.findById(productId)).thenReturn(Optional.of(product));
        when(insurancePolicyRepository.save(any(InsurancePolicy.class))).thenAnswer(inv -> inv.getArgument(0));

        RenewPolicyResponse response = renewPolicyService.renewPolicy(policyId);

        assertEquals(PolicyStatus.ACTIVE, response.getStatus());
        assertEquals(currentEnd.plusMonths(12), response.getEndDate());
        assertEquals(new BigDecimal("3850.00"), response.getCalculatedPremium());
        verify(insuranceEventProducer).publishPolicyEvent(eq(InsuranceEventType.POLICY_RENEWED), eq(policy));
    }

    @Test
    void renewPolicy_CancelledPolicy_ThrowsInvalidPolicyStatusException() {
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

        assertThrows(InvalidPolicyStatusException.class, () -> renewPolicyService.renewPolicy(policyId));
        verify(insurancePolicyRepository, never()).save(any());
    }
}
