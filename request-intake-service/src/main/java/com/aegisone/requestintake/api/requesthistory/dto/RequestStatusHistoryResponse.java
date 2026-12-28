package com.aegisone.requestintake.api.requesthistory.dto;

import com.aegisone.requestintake.common.entity.RequestStatus;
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
public class RequestStatusHistoryResponse {

    private UUID id;
    private String requestId;
    private RequestStatus previousStatus;
    private RequestStatus currentStatus;
    private String remarks;
    private Instant createdAt;
}
