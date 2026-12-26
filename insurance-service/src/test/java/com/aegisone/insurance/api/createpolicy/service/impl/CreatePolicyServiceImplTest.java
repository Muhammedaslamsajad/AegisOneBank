package com.aegisone.insurance.api.createpolicy.service.impl;

import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyRequest;
import com.aegisone.insurance.api.createpolicy.dto.CreatePolicyResponse;
import com.aegisone.insurance.api.createpolicy.helper.CreatePolicyHelper;
import com.aegisone.insurance.common.client.CoreBankingAccountResponse;
import com.aegisone.insurance.common.client.CoreBankingClient;
import com.aegisone.insurance.common.entity.InsuranceCategory;
import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.entity.PaymentFrequency;
import com.aegisone.insurance.common.entity.PolicyStatus;
import com.aegisone.insurance.common.event.InsuranceEventProducer;
import com.aegisone.insurance.common.event.InsuranceEventType;
import com.aegisone.insurance.common.exception.AccountValidationException;
import com.aegisone.insurance.common.exception.CoreBankingServiceException;
import com.aegisone.insurance.common.exception.InvalidCoverageException;
import com.aegisone.insurance.common.repository.InsurancePolicyRepository;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreatePolicyServiceImplTest {

    @Mock
    private InsurancePolicyRepository insurancePolicyRepository;
    @Mock
    private InsuranceProductRepository insuranceProductRepository;
    @Mock
    private CoreBankingClient coreBankingClient;
    @Mock
    private InsuranceEventProducer insuranceEventProducer;

    private CreatePolicyServiceImpl createPolicyService;

    @BeforeEach
    void setUp() {
        createPolicyService = new CreatePolicyServiceImpl(
                insurancePolicyRepository,
                insuranceProductRepository,
                coreBankingClient,
                new CreatePolicyHelper(),
                insuranceEventProducer
        );
    }

    private InsuranceProduct sampleProduct(UUID productId) {
        return InsuranceProduct.builder()
                .id(productId)
                .productCode("HLTH-CARE-01")
                .name("Aegis Health Plus")
                .category(InsuranceCategory.HEALTH)
                .minCoverageAmount(new BigDecimal("10000.00"))
                .maxCoverageAmount(new BigDecimal("500000.00"))
                .minDeductible(new BigDecimal("250.00"))
                .maxDeductible(new BigDecimal("10000.00"))
                .baseAnnualRate(new BigDecimal("0.0400"))
                .termMonthsDefault(12)
                .active(true)
                .build();
    }

    @Test
    void createPolicy_Success_ValidatesAccountCalculatesPremiumAndPublishesEvent() {
        UUID accountId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        UUID policyId = UUID.randomUUID();

        CoreBankingAccountResponse account = CoreBankingAccountResponse.builder()
                .id(accountId)
                .customerId("CUST-1001")
                .status("ACTIVE")
                .build();

        InsuranceProduct product = sampleProduct(productId);

        CreatePolicyRequest request = CreatePolicyRequest.builder()
                .productId(productId)
                .accountId(accountId)
                .customerId("CUST-1001")
                .coverageAmount(new BigDecimal("100000.00"))
                .deductibleAmount(new BigDecimal("1000.00"))
                .paymentFrequency(PaymentFrequency.ANNUAL)
                .startDate(LocalDate.of(2026, 1, 1))
                .build();

        when(coreBankingClient.getAccount(accountId)).thenReturn(account);
        when(insuranceProductRepository.findById(productId)).thenReturn(Optional.of(product));
        when(insurancePolicyRepository.existsByPolicyNumber(anyString())).thenReturn(false);
        when(insurancePolicyRepository.save(any(InsurancePolicy.class))).thenAnswer(inv -> {
            InsurancePolicy p = inv.getArgument(0);
            p.setId(policyId);
            p.setCreatedAt(Instant.now());
            return p;
        });

        CreatePolicyResponse response = createPolicyService.createPolicy(request);

        assertNotNull(response);
        assertEquals(policyId, response.getId());
        assertTrue(response.getPolicyNumber().startsWith("POL-"));
        assertEquals(PolicyStatus.ACTIVE, response.getStatus());
        assertEquals(new BigDecimal("3850.00"), response.getCalculatedPremium());
        assertEquals(LocalDate.of(2027, 1, 1), response.getEndDate());
        verify(insuranceEventProducer).publishPolicyEvent(eq(InsuranceEventType.POLICY_CREATED), any(InsurancePolicy.class));
    }

    @Test
    void createPolicy_AccountInactive_ThrowsAccountValidationException() {
        UUID accountId = UUID.randomUUID();
        CoreBankingAccountResponse account = CoreBankingAccountResponse.builder()
                .id(accountId)
                .customerId("CUST-1001")
                .status("BLOCKED")
                .build();

        CreatePolicyRequest request = CreatePolicyRequest.builder()
                .productId(UUID.randomUUID())
                .accountId(accountId)
                .customerId("CUST-1001")
                .coverageAmount(new BigDecimal("50000.00"))
                .deductibleAmount(new BigDecimal("500.00"))
                .paymentFrequency(PaymentFrequency.MONTHLY)
                .build();

        when(coreBankingClient.getAccount(accountId)).thenReturn(account);

        assertThrows(AccountValidationException.class, () -> createPolicyService.createPolicy(request));
        verify(insurancePolicyRepository, never()).save(any());
    }

    @Test
    void createPolicy_CustomerMismatch_ThrowsAccountValidationException() {
        UUID accountId = UUID.randomUUID();
        CoreBankingAccountResponse account = CoreBankingAccountResponse.builder()
                .id(accountId)
                .customerId("CUST-OTHER")
                .status("ACTIVE")
                .build();

        CreatePolicyRequest request = CreatePolicyRequest.builder()
                .productId(UUID.randomUUID())
                .accountId(accountId)
                .customerId("CUST-1001")
                .coverageAmount(new BigDecimal("50000.00"))
                .deductibleAmount(new BigDecimal("500.00"))
                .paymentFrequency(PaymentFrequency.MONTHLY)
                .build();

        when(coreBankingClient.getAccount(accountId)).thenReturn(account);

        assertThrows(AccountValidationException.class, () -> createPolicyService.createPolicy(request));
        verify(insurancePolicyRepository, never()).save(any());
    }

    @Test
    void createPolicy_CoreBankingUnavailable_ThrowsCoreBankingServiceException() {
        UUID accountId = UUID.randomUUID();
        CreatePolicyRequest request = CreatePolicyRequest.builder()
                .productId(UUID.randomUUID())
                .accountId(accountId)
                .customerId("CUST-1001")
                .coverageAmount(new BigDecimal("50000.00"))
                .deductibleAmount(new BigDecimal("500.00"))
                .paymentFrequency(PaymentFrequency.MONTHLY)
                .build();

        when(coreBankingClient.getAccount(accountId))
                .thenThrow(new CoreBankingServiceException("Unavailable"));

        assertThrows(CoreBankingServiceException.class, () -> createPolicyService.createPolicy(request));
        verify(insurancePolicyRepository, never()).save(any());
    }

    @Test
    void createPolicy_CoverageOutOfBounds_ThrowsInvalidCoverageException() {
        UUID accountId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        when(coreBankingClient.getAccount(accountId)).thenReturn(
                CoreBankingAccountResponse.builder().id(accountId).customerId("CUST-1001").status("ACTIVE").build());
        when(insuranceProductRepository.findById(productId)).thenReturn(Optional.of(sampleProduct(productId)));

        CreatePolicyRequest request = CreatePolicyRequest.builder()
                .productId(productId)
                .accountId(accountId)
                .customerId("CUST-1001")
                .coverageAmount(new BigDecimal("5000.00"))
                .deductibleAmount(new BigDecimal("500.00"))
                .paymentFrequency(PaymentFrequency.ANNUAL)
                .build();

        assertThrows(InvalidCoverageException.class, () -> createPolicyService.createPolicy(request));
        verify(insurancePolicyRepository, never()).save(any());
    }

    @Test
    void createPolicy_DeductibleOutOfBounds_ThrowsInvalidCoverageException() {
        UUID accountId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        when(coreBankingClient.getAccount(accountId)).thenReturn(
                CoreBankingAccountResponse.builder().id(accountId).customerId("CUST-1001").status("ACTIVE").build());
        when(insuranceProductRepository.findById(productId)).thenReturn(Optional.of(sampleProduct(productId)));

        CreatePolicyRequest request = CreatePolicyRequest.builder()
                .productId(productId)
                .accountId(accountId)
                .customerId("CUST-1001")
                .coverageAmount(new BigDecimal("50000.00"))
                .deductibleAmount(new BigDecimal("50.00"))
                .paymentFrequency(PaymentFrequency.ANNUAL)
                .build();

        assertThrows(InvalidCoverageException.class, () -> createPolicyService.createPolicy(request));
        verify(insurancePolicyRepository, never()).save(any());
    }
}
