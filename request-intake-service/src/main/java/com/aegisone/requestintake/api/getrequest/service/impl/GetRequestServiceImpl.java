package com.aegisone.requestintake.api.getrequest.service.impl;

import com.aegisone.requestintake.api.getrequest.dto.RequestRecordResponse;
import com.aegisone.requestintake.api.getrequest.helper.GetRequestHelper;
import com.aegisone.requestintake.api.getrequest.service.GetRequestService;
import com.aegisone.requestintake.common.constant.RequestIntakeConstants;
import com.aegisone.requestintake.common.entity.RequestRecord;
import com.aegisone.requestintake.common.exception.RequestNotFoundException;
import com.aegisone.requestintake.common.repository.RequestRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetRequestServiceImpl implements GetRequestService {

    private final RequestRecordRepository requestRecordRepository;
    private final GetRequestHelper getRequestHelper;

    @Override
    @Transactional(readOnly = true)
    public RequestRecordResponse getRequest(String requestId) {
        RequestRecord record = requestRecordRepository.findByRequestId(requestId)
                .orElseThrow(() -> new RequestNotFoundException(RequestIntakeConstants.MSG_REQUEST_NOT_FOUND + requestId));
        return getRequestHelper.toResponse(record);
    }
}
