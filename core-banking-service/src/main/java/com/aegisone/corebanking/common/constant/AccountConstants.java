package com.aegisone.corebanking.common.constant;

import java.util.UUID;

public final class AccountConstants {

    private AccountConstants() {
    }

    public static final String BASE_API_PATH = "/api/v1/accounts";
    public static final String TRANSACTIONS_API_PATH = "/api/v1/transactions";
    public static final String TOPIC_ACCOUNT_EVENTS = "account-events";
    public static final String DEFAULT_CURRENCY = "USD";
    public static final String ACCOUNT_NUMBER_PREFIX = "AOB";

    // System Ledger References
    public static final String SYSTEM_CASH_ACCOUNT_REF = "CASH_VAULT";
    public static final UUID SYSTEM_CASH_ACCOUNT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    // Error Codes
    public static final String ERR_ACCOUNT_NOT_FOUND = "ERR_ACCOUNT_NOT_FOUND";
    public static final String ERR_INVALID_ACCOUNT_STATUS = "ERR_INVALID_ACCOUNT_STATUS";
    public static final String ERR_INSUFFICIENT_BALANCE = "ERR_INSUFFICIENT_BALANCE";
    public static final String ERR_DUPLICATE_TRANSACTION = "ERR_DUPLICATE_TRANSACTION";
    public static final String ERR_OPTIMISTIC_LOCK = "ERR_CONCURRENT_MODIFICATION";
    public static final String ERR_VALIDATION = "ERR_VALIDATION_FAILED";
    public static final String ERR_INTERNAL = "ERR_INTERNAL_SERVER_ERROR";

    // Standard Messages
    public static final String MSG_ACCOUNT_NOT_FOUND = "Account not found with ID: ";
    public static final String MSG_ACCOUNT_CLOSED_CANNOT_UPDATE = "Cannot update status of a CLOSED account.";
    public static final String MSG_ACCOUNT_NOT_ACTIVE = "Account is not ACTIVE. Current status: ";
    public static final String MSG_INSUFFICIENT_BALANCE = "Insufficient balance for account: ";
    public static final String MSG_DUPLICATE_TRANSACTION = "Duplicate transaction detected for idempotencyKey: ";
    public static final String MSG_SAME_ACCOUNT_TRANSFER = "Source and target accounts must be different.";
    public static final String MSG_CURRENCY_MISMATCH = "Source and target account currencies must match.";
    public static final String MSG_CONCURRENT_MODIFICATION = "Account was modified concurrently. Please retry.";
    public static final String MSG_INTERNAL_ERROR = "An unexpected error occurred while processing the request.";
}
