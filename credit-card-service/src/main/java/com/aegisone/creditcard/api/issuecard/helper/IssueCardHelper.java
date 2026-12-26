package com.aegisone.creditcard.api.issuecard.helper;

import com.aegisone.creditcard.api.issuecard.dto.IssueCardRequest;
import com.aegisone.creditcard.api.issuecard.dto.IssueCardResponse;
import com.aegisone.creditcard.common.client.CoreBankingAccountResponse;
import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.exception.AccountValidationException;
import com.aegisone.creditcard.common.exception.InvalidLimitException;
import com.aegisone.creditcard.common.util.CardMetricsUtil;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.YearMonth;
import java.util.UUID;

@Component
public class IssueCardHelper {

    private static final SecureRandom RANDOM = new SecureRandom();

    public void validateLinkedAccount(CoreBankingAccountResponse account, String requestedCustomerId) {
        if (!CreditCardConstants.ACTIVE_ACCOUNT_STATUS.equalsIgnoreCase(account.getStatus())) {
            throw new AccountValidationException(
                    "Linked bank account is not ACTIVE. Current status: " + account.getStatus());
        }
        if (!requestedCustomerId.equals(account.getCustomerId())) {
            throw new AccountValidationException(
                    "Linked bank account does not belong to customerId: " + requestedCustomerId);
        }
    }

    public CreditCard toEntity(IssueCardRequest request) {
        BigDecimal creditLimit = request.getCreditLimit().setScale(2, RoundingMode.HALF_UP);
        BigDecimal dailyLimit = request.getDailySpendingLimit() != null
                ? request.getDailySpendingLimit().setScale(2, RoundingMode.HALF_UP)
                : creditLimit;

        if (dailyLimit.compareTo(creditLimit) > 0) {
            throw new InvalidLimitException("dailySpendingLimit cannot exceed creditLimit.");
        }

        String lastFour = String.format("%04d", RANDOM.nextInt(10000));
        YearMonth expiry = YearMonth.now().plusYears(4);

        return CreditCard.builder()
                .maskedCardNumber(CreditCardConstants.MASKED_CARD_PREFIX + lastFour)
                .lastFourDigits(lastFour)
                .cardToken(UUID.randomUUID())
                .expiryMonth(expiry.getMonthValue())
                .expiryYear(expiry.getYear())
                .cardNetwork(request.getCardNetwork())
                .cardType(request.getCardType())
                .accountId(request.getAccountId())
                .customerId(request.getCustomerId())
                .status(CardStatus.PENDING_ACTIVATION)
                .creditLimit(creditLimit)
                .availableLimit(creditLimit)
                .outstandingBalance(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .dailySpendingLimit(dailyLimit)
                .internationalUsageEnabled(Boolean.TRUE.equals(request.getInternationalUsageEnabled()))
                .contactlessEnabled(request.getContactlessEnabled() == null || request.getContactlessEnabled())
                .build();
    }

    public IssueCardResponse toResponse(CreditCard card) {
        return IssueCardResponse.builder()
                .id(card.getId())
                .maskedCardNumber(card.getMaskedCardNumber())
                .lastFourDigits(card.getLastFourDigits())
                .cardToken(card.getCardToken())
                .expiryMonth(card.getExpiryMonth())
                .expiryYear(card.getExpiryYear())
                .cardNetwork(card.getCardNetwork())
                .cardType(card.getCardType())
                .accountId(card.getAccountId())
                .customerId(card.getCustomerId())
                .status(card.getStatus())
                .creditLimit(card.getCreditLimit())
                .availableLimit(card.getAvailableLimit())
                .outstandingBalance(card.getOutstandingBalance())
                .dailySpendingLimit(card.getDailySpendingLimit())
                .creditUtilizationPercent(
                        CardMetricsUtil.calculateUtilizationPercent(card.getOutstandingBalance(), card.getCreditLimit()))
                .internationalUsageEnabled(card.isInternationalUsageEnabled())
                .contactlessEnabled(card.isContactlessEnabled())
                .createdAt(card.getCreatedAt())
                .build();
    }
}
