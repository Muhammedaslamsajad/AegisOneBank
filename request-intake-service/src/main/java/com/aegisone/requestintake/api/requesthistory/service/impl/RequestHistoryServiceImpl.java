package com.aegisone.requestintake.api.requesthistory.service.impl;

import com.aegisone.requestintake.api.requesthistory.dto.RequestStatusHistoryResponse;
import com.aegisone.requestintake.api.requesthistory.helper.RequestHistoryHelper;
import com.aegisone.requestintake.api.requesthistory.service.RequestHistoryService;
import com.aegisone.requestintake.common.constant.RequestIntakeConstants;
import com.aegisone.requestintake.common.exception.RequestNotFoundException;
import com.aegisone.requestintake.common.repository.RequestRecordRepository;
import com.aegisone.requestintake.common.repository.RequestStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestHistoryServiceImpl implements RequestHistoryService {

    private final RequestRecordRepository requestRecordRepository;
    private final RequestStatusHistoryRepository statusHistoryRepository;
    private final RequestHistoryHelper requestHistoryHelper;

    @Override
    @Transactional(readOnly = true)
    public List<RequestStatusHistoryResponse> getHistory(String requestId) {
        if (requestRecordRepository.findByRequestId(requestId).isEmpty()) {
            throw new RequestNotFoundException(RequestIntakeConstants.MSG_REQUEST_NOT_FOUND + requestId);
        }
        return requestHistoryHelper.toResponseList(
                statusHistoryRepository.findByRequestIdOrderByCreatedAtAsc(requestId));
    }
}
