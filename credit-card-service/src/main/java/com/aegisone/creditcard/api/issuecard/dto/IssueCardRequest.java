package com.aegisone.creditcard.api.issuecard.dto;

import com.aegisone.creditcard.common.entity.CardNetwork;
import com.aegisone.creditcard.common.entity.CardType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueCardRequest {

    @NotNull(message = "accountId is required")
    private UUID accountId;

    @NotBlank(message = "customerId is required")
    @Size(max = 64, message = "customerId must not exceed 64 characters")
    private String customerId;

    @NotNull(message = "cardNetwork is required")
    private CardNetwork cardNetwork;

    @NotNull(message = "cardType is required")
    private CardType cardType;

    @NotNull(message = "creditLimit is required")
    @DecimalMin(value = "100.00", inclusive = true, message = "creditLimit must be at least 100.00")
    private BigDecimal creditLimit;

    @DecimalMin(value = "1.00", inclusive = true, message = "dailySpendingLimit must be at least 1.00")
    private BigDecimal dailySpendingLimit;

    private Boolean internationalUsageEnabled;
    private Boolean contactlessEnabled;
}
