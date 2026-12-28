package com.aegisone.requestintake.api.submitrequest.service.impl;

import com.aegisone.requestintake.api.submitrequest.dto.SubmitRequestDto;
import com.aegisone.requestintake.api.submitrequest.dto.SubmitRequestResponse;
import com.aegisone.requestintake.api.submitrequest.helper.SubmitRequestHelper;
import com.aegisone.requestintake.api.submitrequest.service.SubmitRequestService;
import com.aegisone.requestintake.common.client.DownstreamDispatchClient;
import com.aegisone.requestintake.common.client.DownstreamRoute;
import com.aegisone.requestintake.common.constant.RequestIntakeConstants;
import com.aegisone.requestintake.common.entity.RequestRecord;
import com.aegisone.requestintake.common.entity.RequestStatus;
import com.aegisone.requestintake.common.entity.RequestValidationError;
import com.aegisone.requestintake.common.exception.RequestValidationException;
import com.aegisone.requestintake.common.repository.RequestRecordRepository;
import com.aegisone.requestintake.common.repository.RequestStatusHistoryRepository;
import com.aegisone.requestintake.common.repository.RequestValidationErrorRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmitRequestServiceImpl implements SubmitRequestService {

    private final RequestRecordRepository requestRecordRepository;
    private final RequestValidationErrorRepository validationErrorRepository;
    private final RequestStatusHistoryRepository statusHistoryRepository;
    private final SubmitRequestHelper submitRequestHelper;
    private final DownstreamDispatchClient downstreamDispatchClient;

    @Override
    @Transactional(noRollbackFor = RequestValidationException.class)
    public SubmitRequestResponse submitRequest(
            SubmitRequestDto request,
            String idempotencyKeyHeader,
            String userId,
            String userRoles) {

        String idempotencyKey = submitRequestHelper.resolveIdempotencyKey(idempotencyKeyHeader, request);

        if (idempotencyKey != null) {
            Optional<RequestRecord> existing = requestRecordRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return submitRequestHelper.toDuplicateResponse(existing.get());
            }
        }

        String requestId = submitRequestHelper.generateRequestId();
        List<RequestValidationError> validationErrors =
                submitRequestHelper.validateStructure(requestId, idempotencyKey, request);

        String targetService = (request != null && request.getTargetService() != null)
                ? request.getTargetService().trim() : "UNKNOWN";
        String eventType = (request != null && request.getEventType() != null)
                ? request.getEventType().trim() : "UNKNOWN";
        String sourceService = (request != null && request.getSourceService() != null && !request.getSourceService().isBlank())
                ? request.getSourceService().trim() : RequestIntakeConstants.DEFAULT_SOURCE_SERVICE;
        String payloadJson = (request != null && request.getPayload() != null)
                ? request.getPayload().toString() : "{}";

        if (!validationErrors.isEmpty()) {
            String effectiveKey = idempotencyKey != null ? idempotencyKey : "INVALID-" + requestId;
            RequestRecord failedRecord = RequestRecord.builder()
                    .requestId(requestId)
                    .idempotencyKey(effectiveKey)
                    .eventType(eventType)
                    .sourceService(sourceService)
                    .targetService(targetService)
                    .requestPayload(payloadJson)
                    .status(RequestStatus.VERIFICATION_FAILED)
                    .retryCount(0)
                    .build();
            requestRecordRepository.save(failedRecord);
            validationErrorRepository.saveAll(validationErrors);
            statusHistoryRepository.saveAll(List.of(
                    submitRequestHelper.buildHistory(requestId, null, RequestStatus.RECEIVED, "Request received."),
                    submitRequestHelper.buildHistory(requestId, RequestStatus.RECEIVED, RequestStatus.VERIFICATION_FAILED,
                            "Structural/header validation failed.")
            ));

            List<String> errorMessages = validationErrors.stream()
                    .map(e -> e.getValidationCode() + ": " + e.getValidationMessage())
                    .toList();
            throw new RequestValidationException(requestId, "Request intake validation failed.", errorMessages);
        }

        RequestRecord record = RequestRecord.builder()
                .requestId(requestId)
                .idempotencyKey(idempotencyKey)
                .eventType(eventType)
                .sourceService(sourceService)
                .targetService(targetService)
                .requestPayload(payloadJson)
                .status(RequestStatus.PROCESSING)
                .retryCount(0)
                .build();
        requestRecordRepository.save(record);

        statusHistoryRepository.saveAll(List.of(
                submitRequestHelper.buildHistory(requestId, null, RequestStatus.RECEIVED, "Request received."),
                submitRequestHelper.buildHistory(requestId, RequestStatus.RECEIVED, RequestStatus.VERIFIED, "Intake validation succeeded."),
                submitRequestHelper.buildHistory(requestId, RequestStatus.VERIFIED, RequestStatus.DISPATCHED, "Dispatched to " + targetService + "."),
                submitRequestHelper.buildHistory(requestId, RequestStatus.DISPATCHED, RequestStatus.PROCESSING, "Downstream processing started.")
        ));

        DownstreamRoute route = submitRequestHelper.resolveRoute(targetService, eventType);
        String resolvedPath = submitRequestHelper.resolvePath(route, request.getPayload());

        try {
            ResponseEntity<JsonNode> downstreamResponse = downstreamDispatchClient.dispatch(
                    route.serviceName(),
                    route.method(),
                    resolvedPath,
                    request.getPayload(),
                    requestId,
                    idempotencyKey,
                    userId,
                    userRoles
            );

            record.setStatus(RequestStatus.COMPLETED);
            requestRecordRepository.save(record);
            statusHistoryRepository.save(submitRequestHelper.buildHistory(
                    requestId, RequestStatus.PROCESSING, RequestStatus.COMPLETED, "Downstream operation succeeded."));

            return submitRequestHelper.toResponse(
                    record, "Request processed successfully.", downstreamResponse.getBody());

        } catch (HttpClientErrorException ex) {
            log.warn("Downstream 4xx for requestId={}: {}", requestId, ex.getMessage());
            record.setStatus(RequestStatus.FAILED);
            requestRecordRepository.save(record);
            statusHistoryRepository.save(submitRequestHelper.buildHistory(
                    requestId, RequestStatus.PROCESSING, RequestStatus.FAILED,
                    "Downstream rejected request (" + ex.getStatusCode() + ")."));

            return submitRequestHelper.toResponse(
                    record, "Downstream rejected request: " + ex.getStatusCode(), null);

        } catch (HttpServerErrorException | ResourceAccessException ex) {
            log.error("Downstream unavailable/5xx for requestId={}: {}", requestId, ex.getMessage());
            record.setStatus(RequestStatus.RETRY_PENDING);
            record.setRetryCount(record.getRetryCount() + 1);
            requestRecordRepository.save(record);
            statusHistoryRepository.save(submitRequestHelper.buildHistory(
                    requestId, RequestStatus.PROCESSING, RequestStatus.RETRY_PENDING,
                    "Downstream error/unavailable; marked RETRY_PENDING."));

            return submitRequestHelper.toResponse(
                    record, "Downstream unavailable; marked RETRY_PENDING.", null);
        }
    }
}
