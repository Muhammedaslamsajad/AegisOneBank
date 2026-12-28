package com.aegisone.requestintake.api.requesthistory.helper;

import com.aegisone.requestintake.api.requesthistory.dto.RequestStatusHistoryResponse;
import com.aegisone.requestintake.common.entity.RequestStatusHistory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RequestHistoryHelper {

    public List<RequestStatusHistoryResponse> toResponseList(List<RequestStatusHistory> history) {
        return history.stream()
                .map(entry -> RequestStatusHistoryResponse.builder()
                        .id(entry.getId())
                        .requestId(entry.getRequestId())
                        .previousStatus(entry.getPreviousStatus())
                        .currentStatus(entry.getCurrentStatus())
                        .remarks(entry.getRemarks())
                        .createdAt(entry.getCreatedAt())
                        .build())
                .toList();
    }
}
