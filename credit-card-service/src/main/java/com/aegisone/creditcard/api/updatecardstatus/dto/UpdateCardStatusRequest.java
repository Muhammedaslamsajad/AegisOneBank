package com.aegisone.creditcard.api.updatecardstatus.dto;

import com.aegisone.creditcard.common.entity.CardStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCardStatusRequest {

    @NotNull(message = "status is required")
    private CardStatus status;
}
