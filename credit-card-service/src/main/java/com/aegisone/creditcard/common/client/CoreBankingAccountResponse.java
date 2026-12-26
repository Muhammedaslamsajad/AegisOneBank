package com.aegisone.creditcard.common.client;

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
public class CoreBankingAccountResponse {

    private UUID id;
    private String accountNumber;
    private String customerId;
    private String accountHolderName;
    private String accountType;
    private BigDecimal balance;
    private String currency;
    private String status;
}
