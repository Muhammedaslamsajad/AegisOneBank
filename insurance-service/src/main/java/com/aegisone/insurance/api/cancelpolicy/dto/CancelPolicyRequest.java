package com.aegisone.insurance.api.cancelpolicy.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelPolicyRequest {

    @Size(max = 255, message = "reason must not exceed 255 characters")
    private String reason;
}
