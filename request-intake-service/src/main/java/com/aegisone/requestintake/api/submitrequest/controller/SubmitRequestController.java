package com.aegisone.requestintake.api.submitrequest.controller;

import com.aegisone.requestintake.api.submitrequest.dto.SubmitRequestDto;
import com.aegisone.requestintake.api.submitrequest.dto.SubmitRequestResponse;
import com.aegisone.requestintake.api.submitrequest.service.SubmitRequestService;
import com.aegisone.requestintake.common.constant.RequestIntakeConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(RequestIntakeConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class SubmitRequestController {

    private final SubmitRequestService submitRequestService;

    @PostMapping
    public ResponseEntity<SubmitRequestResponse> submitRequest(
            @RequestBody(required = false) SubmitRequestDto request,
            @RequestHeader(value = RequestIntakeConstants.HEADER_IDEMPOTENCY_KEY, required = false) String idempotencyKey,
            @RequestHeader(value = RequestIntakeConstants.HEADER_USER_ID, required = false) String userId,
            @RequestHeader(value = RequestIntakeConstants.HEADER_USER_ROLES, required = false) String userRoles) {
        return ResponseEntity.ok(submitRequestService.submitRequest(request, idempotencyKey, userId, userRoles));
    }
}
