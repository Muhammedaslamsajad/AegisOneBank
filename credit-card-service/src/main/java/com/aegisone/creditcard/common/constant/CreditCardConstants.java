package com.aegisone.creditcard.common.constant;

public final class CreditCardConstants {

    private CreditCardConstants() {
    }

    public static final String BASE_API_PATH = "/api/v1/cards";
    public static final String TOPIC_CREDIT_CARD_EVENTS = "credit-card-events";
    public static final String CORE_BANKING_SERVICE_BASE_URL = "http://core-banking-service";
    public static final String CORE_BANKING_ACCOUNTS_PATH = "/api/v1/accounts/{accountId}";
    public static final String MASKED_CARD_PREFIX = "****-****-****-";
    public static final String ACTIVE_ACCOUNT_STATUS = "ACTIVE";

    // Error Codes
    public static final String ERR_CARD_NOT_FOUND = "ERR_CARD_NOT_FOUND";
    public static final String ERR_INVALID_CARD_STATUS = "ERR_INVALID_CARD_STATUS";
    public static final String ERR_INVALID_LIMIT = "ERR_INVALID_LIMIT";
    public static final String ERR_ACCOUNT_VALIDATION = "ERR_ACCOUNT_VALIDATION_FAILED";
    public static final String ERR_CORE_BANKING_UNAVAILABLE = "ERR_CORE_BANKING_UNAVAILABLE";
    public static final String ERR_OPTIMISTIC_LOCK = "ERR_CONCURRENT_MODIFICATION";
    public static final String ERR_VALIDATION = "ERR_VALIDATION_FAILED";
    public static final String ERR_INTERNAL = "ERR_INTERNAL_SERVER_ERROR";

    // Standard Messages
    public static final String MSG_CARD_NOT_FOUND = "Credit card not found with ID: ";
    public static final String MSG_CANNOT_UPDATE_TERMINAL_CARD = "Cannot update status of a permanently BLOCKED or CLOSED card.";
    public static final String MSG_ONLY_ACTIVE_CAN_FREEZE = "Only ACTIVE cards can be frozen. Current status: ";
    public static final String MSG_ONLY_FROZEN_CAN_UNFREEZE = "Only FROZEN cards can be unfrozen. Current status: ";
    public static final String MSG_LIMIT_UPDATE_BLOCKED_CLOSED = "Cannot update limits for a BLOCKED or CLOSED card.";
    public static final String MSG_CONCURRENT_MODIFICATION = "Credit card was modified concurrently. Please retry.";
    public static final String MSG_CORE_BANKING_UNAVAILABLE = "Core Banking Service is currently unavailable. Please try again later.";
    public static final String MSG_INTERNAL_ERROR = "An unexpected error occurred while processing the request.";
}
