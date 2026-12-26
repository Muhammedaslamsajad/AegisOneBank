package com.aegisone.insurance.api.updatepolicy.dto;

import com.aegisone.insurance.common.entity.PaymentFrequency;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePolicyRequest {

    @DecimalMin(value = "0.01", inclusive = true, message = "coverageAmount must be greater than zero")
    private BigDecimal coverageAmount;

    @DecimalMin(value = "0.00", inclusive = true, message = "deductibleAmount must be zero or positive")
    private BigDecimal deductibleAmount;

    private PaymentFrequency paymentFrequency;

    private Boolean autoRenew;
}
