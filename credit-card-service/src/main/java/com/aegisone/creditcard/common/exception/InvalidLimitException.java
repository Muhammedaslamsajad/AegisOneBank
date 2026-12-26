package com.aegisone.creditcard.common.exception;

public class InvalidLimitException extends RuntimeException {

    public InvalidLimitException(String message) {
        super(message);
    }
}
