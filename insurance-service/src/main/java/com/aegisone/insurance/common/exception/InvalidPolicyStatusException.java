package com.aegisone.insurance.common.exception;

public class InvalidPolicyStatusException extends RuntimeException {

    public InvalidPolicyStatusException(String message) {
        super(message);
    }
}
