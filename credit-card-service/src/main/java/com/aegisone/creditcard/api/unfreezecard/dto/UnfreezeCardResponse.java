package com.aegisone.creditcard.api.unfreezecard.dto;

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
public class UnfreezeCardResponse {

    private UUID id;
    private String maskedCardNumber;
    private CardStatus status;
    private Instant updatedAt;
}
