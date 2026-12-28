package com.aegisone.requestintake.api.requesthistory.controller;

import com.aegisone.requestintake.api.requesthistory.dto.RequestStatusHistoryResponse;
import com.aegisone.requestintake.api.requesthistory.service.RequestHistoryService;
import com.aegisone.requestintake.common.constant.RequestIntakeConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(RequestIntakeConstants.BASE_API_PATH)
@RequiredArgsConstructor
public class RequestHistoryController {

    private final RequestHistoryService requestHistoryService;

    @GetMapping("/{requestId}/history")
    public ResponseEntity<List<RequestStatusHistoryResponse>> getHistory(@PathVariable String requestId) {
        return ResponseEntity.ok(requestHistoryService.getHistory(requestId));
    }
}
