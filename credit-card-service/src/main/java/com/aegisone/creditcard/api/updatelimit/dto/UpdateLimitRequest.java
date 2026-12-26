package com.aegisone.creditcard.api.updatelimit.dto;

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
public class UpdateLimitRequest {

    @DecimalMin(value = "0.01", inclusive = true, message = "creditLimit must be greater than zero")
    private BigDecimal creditLimit;

    @DecimalMin(value = "0.01", inclusive = true, message = "dailySpendingLimit must be greater than zero")
    private BigDecimal dailySpendingLimit;
}
