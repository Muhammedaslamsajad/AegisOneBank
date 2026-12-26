package com.aegisone.insurance.common.exception;

import com.aegisone.insurance.common.constant.InsuranceConstants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleProductNotFound(
            ProductNotFoundException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, InsuranceConstants.ERR_PRODUCT_NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(PolicyNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handlePolicyNotFound(
            PolicyNotFoundException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, InsuranceConstants.ERR_POLICY_NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidPolicyStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidPolicyStatus(
            InvalidPolicyStatusException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, InsuranceConstants.ERR_INVALID_POLICY_STATUS, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidCoverageException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidCoverage(
            InvalidCoverageException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, InsuranceConstants.ERR_INVALID_COVERAGE, ex.getMessage(), request);
    }

    @ExceptionHandler(AccountValidationException.class)
    public ResponseEntity<ApiErrorResponse> handleAccountValidation(
            AccountValidationException ex,
            HttpServletRequest request) {
        HttpStatus status = ex.getHttpStatus() != null ? ex.getHttpStatus() : HttpStatus.BAD_REQUEST;
        return buildErrorResponse(status, InsuranceConstants.ERR_ACCOUNT_VALIDATION, ex.getMessage(), request);
    }

    @ExceptionHandler(CoreBankingServiceException.class)
    public ResponseEntity<ApiErrorResponse> handleCoreBankingUnavailable(
            CoreBankingServiceException ex,
            HttpServletRequest request) {
        log.error("Core Banking communication error on path {}: {}", request.getRequestURI(), ex.getMessage());
        return buildErrorResponse(HttpStatus.SERVICE_UNAVAILABLE, InsuranceConstants.ERR_CORE_BANKING_UNAVAILABLE, ex.getMessage(), request);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleOptimisticLockingFailure(
            ObjectOptimisticLockingFailureException ex,
            HttpServletRequest request) {
        log.warn("Optimistic locking conflict on path {}: {}", request.getRequestURI(), ex.getMessage());
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                InsuranceConstants.ERR_OPTIMISTIC_LOCK,
                InsuranceConstants.MSG_CONCURRENT_MODIFICATION,
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return buildErrorResponse(HttpStatus.BAD_REQUEST, InsuranceConstants.ERR_VALIDATION, message, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, InsuranceConstants.ERR_VALIDATION, ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request) {
        log.error("Unhandled exception on path {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                InsuranceConstants.ERR_INTERNAL,
                InsuranceConstants.MSG_INTERNAL_ERROR,
                request
        );
    }

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            HttpStatus status,
            String errorCode,
            String message,
            HttpServletRequest request) {
        ApiErrorResponse response = ApiErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(request.getRequestURI())
                .build();
        return ResponseEntity.status(status).body(response);
    }
}
