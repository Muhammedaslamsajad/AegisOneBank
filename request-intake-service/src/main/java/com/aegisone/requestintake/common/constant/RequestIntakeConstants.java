package com.aegisone.requestintake.common.constant;

public final class RequestIntakeConstants {

    private RequestIntakeConstants() {
    }

    public static final String BASE_API_PATH = "/api/v1/requests";
    public static final String HEADER_IDEMPOTENCY_KEY = "Idempotency-Key";
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_ROLES = "X-User-Roles";
    public static final String HEADER_REQUEST_ID = "X-Request-Id";
    public static final String DEFAULT_SOURCE_SERVICE = "api-gateway";
    public static final String REQUEST_ID_PREFIX = "REQ-";

    // Target services
    public static final String SVC_CORE_BANKING = "core-banking-service";
    public static final String SVC_CREDIT_CARD = "credit-card-service";
    public static final String SVC_INSURANCE = "insurance-service";

    // Error codes
    public static final String ERR_REQUEST_NOT_FOUND = "ERR_REQUEST_NOT_FOUND";
    public static final String ERR_VALIDATION_FAILED = "ERR_REQUEST_VALIDATION_FAILED";
    public static final String ERR_INTERNAL = "ERR_INTERNAL_SERVER_ERROR";

    // Standard messages
    public static final String MSG_REQUEST_NOT_FOUND = "Request record not found with requestId: ";
    public static final String MSG_INTERNAL_ERROR = "An unexpected error occurred while processing the intake request.";
}
