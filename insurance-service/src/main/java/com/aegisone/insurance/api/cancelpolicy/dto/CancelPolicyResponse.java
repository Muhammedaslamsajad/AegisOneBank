package com.aegisone.insurance.api.cancelpolicy.dto;

import com.aegisone.insurance.common.entity.PolicyStatus;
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
public class CancelPolicyResponse {

    private UUID id;
    private String policyNumber;
    private PolicyStatus status;
    private boolean autoRenew;
    private String cancellationReason;
    private Instant cancelledAt;
}
