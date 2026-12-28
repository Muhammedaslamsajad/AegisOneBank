package com.aegisone.requestintake.common.entity;

public enum RequestStatus {
    RECEIVED,
    VERIFICATION_FAILED,
    VERIFIED,
    DISPATCHED,
    PROCESSING,
    COMPLETED,
    FAILED,
    RETRY_PENDING
}
