package com.aegisone.creditcard.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AccountValidationException extends RuntimeException {

    private final HttpStatus httpStatus;

    public AccountValidationException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public AccountValidationException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
