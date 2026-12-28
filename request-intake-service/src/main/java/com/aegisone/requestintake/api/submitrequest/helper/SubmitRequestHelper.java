package com.aegisone.requestintake.api.submitrequest.helper;

import com.aegisone.requestintake.api.submitrequest.dto.SubmitRequestDto;
import com.aegisone.requestintake.api.submitrequest.dto.SubmitRequestResponse;
import com.aegisone.requestintake.common.client.DownstreamRoute;
import com.aegisone.requestintake.common.constant.RequestIntakeConstants;
import com.aegisone.requestintake.common.entity.RequestRecord;
import com.aegisone.requestintake.common.entity.RequestStatus;
import com.aegisone.requestintake.common.entity.RequestStatusHistory;
import com.aegisone.requestintake.common.entity.RequestValidationError;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class SubmitRequestHelper {

    private static final Map<String, DownstreamRoute> ROUTE_REGISTRY = Map.ofEntries(
            // Core Banking Service
            Map.entry("core-banking-service:CREATE_ACCOUNT",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CORE_BANKING, HttpMethod.POST, "/api/v1/accounts", null)),
            Map.entry("core-banking-service:DEPOSIT_MONEY",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CORE_BANKING, HttpMethod.POST, "/api/v1/accounts/{accountId}/deposit", "accountId")),
            Map.entry("core-banking-service:WITHDRAW_MONEY",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CORE_BANKING, HttpMethod.POST, "/api/v1/accounts/{accountId}/withdraw", "accountId")),
            Map.entry("core-banking-service:UPDATE_ACCOUNT_STATUS",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CORE_BANKING, HttpMethod.PATCH, "/api/v1/accounts/{accountId}/status", "accountId")),
            Map.entry("core-banking-service:TRANSFER_FUNDS",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CORE_BANKING, HttpMethod.POST, "/api/v1/transactions/transfer", null)),

            // Credit Card Service
            Map.entry("credit-card-service:ISSUE_CARD",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CREDIT_CARD, HttpMethod.POST, "/api/v1/cards", null)),
            Map.entry("credit-card-service:UPDATE_CARD_STATUS",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CREDIT_CARD, HttpMethod.PATCH, "/api/v1/cards/{cardId}/status", "cardId")),
            Map.entry("credit-card-service:FREEZE_CARD",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CREDIT_CARD, HttpMethod.POST, "/api/v1/cards/{cardId}/freeze", "cardId")),
            Map.entry("credit-card-service:UNFREEZE_CARD",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CREDIT_CARD, HttpMethod.POST, "/api/v1/cards/{cardId}/unfreeze", "cardId")),
            Map.entry("credit-card-service:UPDATE_CARD_LIMIT",
                    new DownstreamRoute(RequestIntakeConstants.SVC_CREDIT_CARD, HttpMethod.PATCH, "/api/v1/cards/{cardId}/limit", "cardId")),

            // Insurance Service
            Map.entry("insurance-service:CREATE_POLICY",
                    new DownstreamRoute(RequestIntakeConstants.SVC_INSURANCE, HttpMethod.POST, "/api/v1/policies", null)),
            Map.entry("insurance-service:UPDATE_POLICY",
                    new DownstreamRoute(RequestIntakeConstants.SVC_INSURANCE, HttpMethod.PATCH, "/api/v1/policies/{policyId}", "policyId")),
            Map.entry("insurance-service:CANCEL_POLICY",
                    new DownstreamRoute(RequestIntakeConstants.SVC_INSURANCE, HttpMethod.POST, "/api/v1/policies/{policyId}/cancel", "policyId")),
            Map.entry("insurance-service:RENEW_POLICY",
                    new DownstreamRoute(RequestIntakeConstants.SVC_INSURANCE, HttpMethod.POST, "/api/v1/policies/{policyId}/renew", "policyId"))
    );

    public String generateRequestId() {
        return RequestIntakeConstants.REQUEST_ID_PREFIX + UUID.randomUUID();
    }

    public String resolveIdempotencyKey(String headerKey, SubmitRequestDto request) {
        if (headerKey != null && !headerKey.isBlank()) {
            return headerKey.trim();
        }
        if (request != null && request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            return request.getIdempotencyKey().trim();
        }
        return null;
    }

    public List<RequestValidationError> validateStructure(
            String requestId,
            String idempotencyKey,
            SubmitRequestDto request) {

        List<RequestValidationError> errors = new ArrayList<>();

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            errors.add(buildError(requestId, "MISSING_IDEMPOTENCY_KEY",
                    "Idempotency-Key header or idempotencyKey field is required."));
        } else if (idempotencyKey.length() > 128) {
            errors.add(buildError(requestId, "INVALID_IDEMPOTENCY_KEY",
                    "idempotencyKey must not exceed 128 characters."));
        }

        if (request == null) {
            errors.add(buildError(requestId, "MISSING_BODY", "Request body is required."));
            return errors;
        }

        String targetService = request.getTargetService() != null ? request.getTargetService().trim() : null;
        String eventType = request.getEventType() != null ? request.getEventType().trim() : null;

        if (targetService == null || targetService.isBlank()) {
            errors.add(buildError(requestId, "MISSING_TARGET_SERVICE", "targetService is required."));
        }
        if (eventType == null || eventType.isBlank()) {
            errors.add(buildError(requestId, "MISSING_EVENT_TYPE", "eventType is required."));
        }
        if (request.getPayload() == null || request.getPayload().isNull() || !request.getPayload().isObject()) {
            errors.add(buildError(requestId, "INVALID_PAYLOAD", "payload must be a non-null JSON object."));
        }

        if (targetService != null && !targetService.isBlank() && eventType != null && !eventType.isBlank()) {
            DownstreamRoute route = resolveRoute(targetService, eventType);
            if (route == null) {
                errors.add(buildError(requestId, "UNSUPPORTED_ROUTE",
                        "Unsupported targetService/eventType combination: " + targetService + " / " + eventType));
            } else if (route.requiredPathIdField() != null
                    && request.getPayload() != null
                    && request.getPayload().isObject()) {
                JsonNode idNode = request.getPayload().get(route.requiredPathIdField());
                if (idNode == null || idNode.isNull() || idNode.asText().isBlank()) {
                    errors.add(buildError(requestId, "MISSING_PATH_IDENTIFIER",
                            "payload." + route.requiredPathIdField() + " is required for eventType " + eventType));
                }
            }
        }

        return errors;
    }

    public DownstreamRoute resolveRoute(String targetService, String eventType) {
        return ROUTE_REGISTRY.get(targetService.trim() + ":" + eventType.trim());
    }

    public String resolvePath(DownstreamRoute route, JsonNode payload) {
        if (route.requiredPathIdField() == null) {
            return route.pathTemplate();
        }
        String idValue = payload.get(route.requiredPathIdField()).asText().trim();
        return route.pathTemplate().replace("{" + route.requiredPathIdField() + "}", idValue);
    }

    public RequestStatusHistory buildHistory(
            String requestId,
            RequestStatus previousStatus,
            RequestStatus currentStatus,
            String remarks) {
        return RequestStatusHistory.builder()
                .requestId(requestId)
                .previousStatus(previousStatus)
                .currentStatus(currentStatus)
                .remarks(remarks)
                .build();
    }

    public SubmitRequestResponse toDuplicateResponse(RequestRecord existing) {
        return SubmitRequestResponse.builder()
                .requestId(existing.getRequestId())
                .idempotencyKey(existing.getIdempotencyKey())
                .targetService(existing.getTargetService())
                .eventType(existing.getEventType())
                .status(existing.getStatus())
                .retryCount(existing.getRetryCount())
                .duplicate(true)
                .message("Duplicate request detected; returning existing intake record.")
                .timestamp(existing.getUpdatedAt() != null ? existing.getUpdatedAt() : Instant.now())
                .build();
    }

    public SubmitRequestResponse toResponse(RequestRecord record, String message, JsonNode downstreamResponse) {
        return SubmitRequestResponse.builder()
                .requestId(record.getRequestId())
                .idempotencyKey(record.getIdempotencyKey())
                .targetService(record.getTargetService())
                .eventType(record.getEventType())
                .status(record.getStatus())
                .retryCount(record.getRetryCount())
                .duplicate(false)
                .message(message)
                .downstreamResponse(downstreamResponse)
                .timestamp(Instant.now())
                .build();
    }

    private RequestValidationError buildError(String requestId, String code, String message) {
        return RequestValidationError.builder()
                .requestId(requestId)
                .validationCode(code)
                .validationMessage(message)
                .build();
    }
}
