package com.aegisone.creditcard.common.client;

import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.exception.AccountValidationException;
import com.aegisone.creditcard.common.exception.CoreBankingServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CoreBankingClient {

    private final RestClient.Builder loadBalancedRestClientBuilder;

    public CoreBankingAccountResponse getAccount(UUID accountId) {
        try {
            CoreBankingAccountResponse response = loadBalancedRestClientBuilder
                    .baseUrl(CreditCardConstants.CORE_BANKING_SERVICE_BASE_URL)
                    .build()
                    .get()
                    .uri(CreditCardConstants.CORE_BANKING_ACCOUNTS_PATH, accountId)
                    .retrieve()
                    .body(CoreBankingAccountResponse.class);

            if (response == null) {
                throw new CoreBankingServiceException(CreditCardConstants.MSG_CORE_BANKING_UNAVAILABLE);
            }
            return response;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new AccountValidationException("Linked bank account not found with ID: " + accountId, HttpStatus.NOT_FOUND);
        } catch (HttpClientErrorException ex) {
            throw new AccountValidationException("Bank account validation failed: " + ex.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (HttpServerErrorException | ResourceAccessException ex) {
            log.error("Failed to reach core-banking-service for accountId={}: {}", accountId, ex.getMessage());
            throw new CoreBankingServiceException(CreditCardConstants.MSG_CORE_BANKING_UNAVAILABLE, ex);
        }
    }
}
