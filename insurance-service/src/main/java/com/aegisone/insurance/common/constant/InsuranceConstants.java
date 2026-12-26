package com.aegisone.insurance.common.constant;

public final class InsuranceConstants {

    private InsuranceConstants() {
    }

    public static final String PRODUCTS_API_PATH = "/api/v1/insurance/products";
    public static final String POLICIES_API_PATH = "/api/v1/policies";
    public static final String TOPIC_INSURANCE_EVENTS = "insurance-events";
    public static final String CORE_BANKING_SERVICE_BASE_URL = "http://core-banking-service";
    public static final String CORE_BANKING_ACCOUNTS_PATH = "/api/v1/accounts/{accountId}";
    public static final String ACTIVE_ACCOUNT_STATUS = "ACTIVE";
    public static final String POLICY_NUMBER_PREFIX = "POL-";

    // Error Codes
    public static final String ERR_PRODUCT_NOT_FOUND = "ERR_PRODUCT_NOT_FOUND";
    public static final String ERR_POLICY_NOT_FOUND = "ERR_POLICY_NOT_FOUND";
    public static final String ERR_INVALID_POLICY_STATUS = "ERR_INVALID_POLICY_STATUS";
    public static final String ERR_INVALID_COVERAGE = "ERR_INVALID_COVERAGE";
    public static final String ERR_ACCOUNT_VALIDATION = "ERR_ACCOUNT_VALIDATION_FAILED";
    public static final String ERR_CORE_BANKING_UNAVAILABLE = "ERR_CORE_BANKING_UNAVAILABLE";
    public static final String ERR_OPTIMISTIC_LOCK = "ERR_CONCURRENT_MODIFICATION";
    public static final String ERR_VALIDATION = "ERR_VALIDATION_FAILED";
    public static final String ERR_INTERNAL = "ERR_INTERNAL_SERVER_ERROR";

    // Standard Messages
    public static final String MSG_PRODUCT_NOT_FOUND = "Insurance product not found with ID: ";
    public static final String MSG_POLICY_NOT_FOUND = "Insurance policy not found with ID: ";
    public static final String MSG_PRODUCT_INACTIVE = "Insurance product is currently inactive: ";
    public static final String MSG_POLICY_NOT_ACTIVE = "Only ACTIVE policies can be updated. Current status: ";
    public static final String MSG_POLICY_ALREADY_CANCELLED_OR_EXPIRED = "Policy cannot be cancelled in status: ";
    public static final String MSG_POLICY_CANNOT_RENEW_CANCELLED = "Cancelled policies cannot be renewed.";
    public static final String MSG_CONCURRENT_MODIFICATION = "Insurance policy was modified concurrently. Please retry.";
    public static final String MSG_CORE_BANKING_UNAVAILABLE = "Core Banking Service is currently unavailable. Please try again later.";
    public static final String MSG_INTERNAL_ERROR = "An unexpected error occurred while processing the request.";
}
