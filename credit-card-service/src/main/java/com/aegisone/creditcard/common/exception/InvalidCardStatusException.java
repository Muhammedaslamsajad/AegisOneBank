package com.aegisone.creditcard.common.exception;

public class InvalidCardStatusException extends RuntimeException {

    public InvalidCardStatusException(String message) {
        super(message);
    }
}
