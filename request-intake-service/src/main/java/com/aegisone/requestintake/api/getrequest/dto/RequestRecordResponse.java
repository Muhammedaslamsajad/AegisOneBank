package com.aegisone.requestintake.api.getrequest.dto;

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
public class RequestRecordResponse {

    private UUID id;
    private String requestId;
    private String idempotencyKey;
    private String eventType;
    private String sourceService;
    private String targetService;
    private RequestStatus status;
    private int retryCount;
    private Instant createdAt;
    private Instant updatedAt;
}
