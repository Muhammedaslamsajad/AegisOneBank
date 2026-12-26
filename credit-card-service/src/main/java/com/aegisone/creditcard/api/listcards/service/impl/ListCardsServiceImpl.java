package com.aegisone.creditcard.api.listcards.service.impl;

import com.aegisone.creditcard.api.listcards.dto.CardSummaryResponse;
import com.aegisone.creditcard.api.listcards.helper.ListCardsHelper;
import com.aegisone.creditcard.api.listcards.service.ListCardsService;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.repository.CreditCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListCardsServiceImpl implements ListCardsService {

    private final CreditCardRepository creditCardRepository;
    private final ListCardsHelper listCardsHelper;

    @Override
    @Transactional(readOnly = true)
    public List<CardSummaryResponse> listCards(String customerId, UUID accountId) {
        boolean hasCustomerId = customerId != null && !customerId.isBlank();
        boolean hasAccountId = accountId != null;

        List<CreditCard> cards;
        if (hasCustomerId && hasAccountId) {
            cards = creditCardRepository.findByCustomerIdAndAccountId(customerId.trim(), accountId);
        } else if (hasCustomerId) {
            cards = creditCardRepository.findByCustomerId(customerId.trim());
        } else if (hasAccountId) {
            cards = creditCardRepository.findByAccountId(accountId);
        } else {
            cards = creditCardRepository.findAll();
        }
        return listCardsHelper.toResponseList(cards);
    }
}
