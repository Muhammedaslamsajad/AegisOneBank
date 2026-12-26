package com.aegisone.insurance.common.exception;

public class CoreBankingServiceException extends RuntimeException {

    public CoreBankingServiceException(String message) {
        super(message);
    }

    public CoreBankingServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
