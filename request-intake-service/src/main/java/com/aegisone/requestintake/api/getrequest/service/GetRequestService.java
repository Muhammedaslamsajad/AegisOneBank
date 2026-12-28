package com.aegisone.requestintake.api.getrequest.service;

import com.aegisone.requestintake.api.getrequest.dto.RequestRecordResponse;

public interface GetRequestService {

    RequestRecordResponse getRequest(String requestId);
}
