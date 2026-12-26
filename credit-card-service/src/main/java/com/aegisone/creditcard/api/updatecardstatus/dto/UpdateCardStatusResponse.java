package com.aegisone.creditcard.api.updatecardstatus.dto;

import com.aegisone.creditcard.common.entity.CardStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCardStatusResponse {

    private UUID id;
    private String maskedCardNumber;
    private UUID accountId;
    private String customerId;
    private CardStatus status;
    private Instant updatedAt;
}
