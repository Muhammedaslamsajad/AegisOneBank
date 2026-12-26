package com.aegisone.corebanking.api.updateaccountstatus.dto;

import com.aegisone.corebanking.common.entity.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountStatusRequest {

    @NotNull(message = "status is required")
    private AccountStatus status;
}
