package com.aegisone.requestintake.api.getrequest.helper;

import com.aegisone.requestintake.api.getrequest.dto.RequestRecordResponse;
import com.aegisone.requestintake.common.entity.RequestRecord;
import org.springframework.stereotype.Component;

@Component
public class GetRequestHelper {

    public RequestRecordResponse toResponse(RequestRecord record) {
        return RequestRecordResponse.builder()
                .id(record.getId())
                .requestId(record.getRequestId())
                .idempotencyKey(record.getIdempotencyKey())
                .eventType(record.getEventType())
                .sourceService(record.getSourceService())
                .targetService(record.getTargetService())
                .status(record.getStatus())
                .retryCount(record.getRetryCount())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
