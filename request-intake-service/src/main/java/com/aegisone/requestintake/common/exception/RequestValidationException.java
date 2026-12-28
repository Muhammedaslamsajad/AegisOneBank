package com.aegisone.requestintake.common.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class RequestValidationException extends RuntimeException {

    private final String requestId;
    private final List<String> errors;

    public RequestValidationException(String requestId, String message, List<String> errors) {
        super(message);
        this.requestId = requestId;
        this.errors = errors;
    }
}
