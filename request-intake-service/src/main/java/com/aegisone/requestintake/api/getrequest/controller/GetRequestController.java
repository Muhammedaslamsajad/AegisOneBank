package com.aegisone.requestintake.api.getrequest.controller;

import com.aegisone.requestintake.api.getrequest.dto.RequestRecordResponse;
import com.aegisone.requestintake.api.getrequest.service.GetRequestService;
import com.aegisone.requestintake.common.constant.RequestIntakeConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(RequestIntakeConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class GetRequestController {

    private final GetRequestService getRequestService;

    @GetMapping("/{requestId}")
    public ResponseEntity<RequestRecordResponse> getRequest(@PathVariable String requestId) {
        return ResponseEntity.ok(getRequestService.getRequest(requestId));
    }
}
