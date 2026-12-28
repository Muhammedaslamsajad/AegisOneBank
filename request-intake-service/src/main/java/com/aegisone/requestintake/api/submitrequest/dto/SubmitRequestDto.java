package com.aegisone.requestintake.api.submitrequest.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitRequestDto {

    private String targetService;
    private String eventType;
    private String idempotencyKey;
    private String sourceService;
    private JsonNode payload;
}
