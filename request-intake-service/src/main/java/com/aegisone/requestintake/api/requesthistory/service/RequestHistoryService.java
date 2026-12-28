package com.aegisone.requestintake.api.requesthistory.service;

import com.aegisone.requestintake.api.requesthistory.dto.RequestStatusHistoryResponse;

import java.util.List;

public interface RequestHistoryService {

    List<RequestStatusHistoryResponse> getHistory(String requestId);
}
