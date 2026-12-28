package com.aegisone.requestintake.common.client;

import com.aegisone.requestintake.common.constant.RequestIntakeConstants;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class DownstreamDispatchClient {

    private final RestClient.Builder loadBalancedRestClientBuilder;

    public ResponseEntity<JsonNode> dispatch(
            String targetService,
            HttpMethod method,
            String resolvedPath,
            JsonNode payload,
            String requestId,
            String idempotencyKey,
            String userId,
            String userRoles) {

        String baseUrl = "http://" + targetService;
        log.info("Dispatching requestId={} via {} {}{}", requestId, method, baseUrl, resolvedPath);

        RestClient.RequestBodySpec spec = loadBalancedRestClientBuilder
                .baseUrl(baseUrl)
                .build()
                .method(method)
                .uri(resolvedPath)
                .contentType(MediaType.APPLICATION_JSON)
                .header(RequestIntakeConstants.HEADER_REQUEST_ID, requestId)
                .header(RequestIntakeConstants.HEADER_IDEMPOTENCY_KEY, idempotencyKey);

        if (userId != null && !userId.isBlank()) {
            spec = spec.header(RequestIntakeConstants.HEADER_USER_ID, userId);
        }
        if (userRoles != null && !userRoles.isBlank()) {
            spec = spec.header(RequestIntakeConstants.HEADER_USER_ROLES, userRoles);
        }

        if (payload != null && !payload.isNull() && method != HttpMethod.GET) {
            spec = spec.body(payload);
        }

        return spec.retrieve().toEntity(JsonNode.class);
    }
}
