package com.aegisone.insurance.api.createpolicy.dto;

import com.aegisone.insurance.common.entity.PaymentFrequency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePolicyRequest {

    @NotNull(message = "productId is required")
    private UUID productId;

    @NotNull(message = "accountId is required")
    private UUID accountId;

    @NotBlank(message = "customerId is required")
    @Size(max = 64, message = "customerId must not exceed 64 characters")
    private String customerId;

    @NotNull(message = "coverageAmount is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "coverageAmount must be greater than zero")
    private BigDecimal coverageAmount;

    @NotNull(message = "deductibleAmount is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "deductibleAmount must be zero or positive")
    private BigDecimal deductibleAmount;

    @NotNull(message = "paymentFrequency is required")
    private PaymentFrequency paymentFrequency;

    private LocalDate startDate;

    private Boolean autoRenew;
}
