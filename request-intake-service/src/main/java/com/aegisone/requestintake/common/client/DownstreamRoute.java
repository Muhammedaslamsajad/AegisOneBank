package com.aegisone.requestintake.common.client;

import org.springframework.http.HttpMethod;

public record DownstreamRoute(
        String serviceName,
        HttpMethod method,
        String pathTemplate,
        String requiredPathIdField
) {
}
