package com.aegisone.corebanking.api.createaccount.dto;

import com.aegisone.corebanking.common.entity.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {

    @NotBlank(message = "customerId is required")
    @Size(max = 64, message = "customerId must not exceed 64 characters")
    private String customerId;

    @NotBlank(message = "accountHolderName is required")
    @Size(max = 120, message = "accountHolderName must not exceed 120 characters")
    private String accountHolderName;

    @NotNull(message = "accountType is required")
    private AccountType accountType;

    @DecimalMin(value = "0.00", inclusive = true, message = "initialDeposit must be zero or positive")
    private BigDecimal initialDeposit;

    @Pattern(regexp = "^[A-Z]{3}$", message = "currency must be a 3-letter ISO code")
    private String currency;
}
