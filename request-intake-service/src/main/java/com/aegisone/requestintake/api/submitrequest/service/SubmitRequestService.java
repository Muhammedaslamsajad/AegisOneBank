package com.aegisone.requestintake.api.submitrequest.service;

import com.aegisone.requestintake.api.submitrequest.dto.SubmitRequestDto;
import com.aegisone.requestintake.api.submitrequest.dto.SubmitRequestResponse;

public interface SubmitRequestService {

    SubmitRequestResponse submitRequest(
            SubmitRequestDto request,
            String idempotencyKeyHeader,
            String userId,
            String userRoles
    );
}
