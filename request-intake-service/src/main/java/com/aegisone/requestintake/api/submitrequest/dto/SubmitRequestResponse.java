package com.aegisone.requestintake.api.submitrequest.dto;

import com.aegisone.requestintake.common.entity.RequestStatus;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitRequestResponse {

    private String requestId;
    private String idempotencyKey;
    private String targetService;
    private String eventType;
    private RequestStatus status;
    private int retryCount;
    private boolean duplicate;
    private String message;
    private JsonNode downstreamResponse;
    private Instant timestamp;
}
