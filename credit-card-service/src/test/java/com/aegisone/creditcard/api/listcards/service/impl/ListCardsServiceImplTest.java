package com.aegisone.creditcard.api.listcards.service.impl;

import com.aegisone.creditcard.api.listcards.dto.CardSummaryResponse;
import com.aegisone.creditcard.api.listcards.helper.ListCardsHelper;
import com.aegisone.creditcard.common.entity.CardStatus;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.repository.CreditCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListCardsServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;

    private ListCardsServiceImpl listCardsService;

    @BeforeEach
    void setUp() {
        listCardsService = new ListCardsServiceImpl(creditCardRepository, new ListCardsHelper());
    }

    @Test
    void listCards_ByCustomerId_FiltersByCustomerId() {
        CreditCard card = CreditCard.builder()
                .id(UUID.randomUUID())
                .customerId("CUST-1001")
                .status(CardStatus.ACTIVE)
                .creditLimit(new BigDecimal("2000.00"))
                .outstandingBalance(BigDecimal.ZERO)
                .build();

        when(creditCardRepository.findByCustomerId("CUST-1001")).thenReturn(List.of(card));

        List<CardSummaryResponse> result = listCardsService.listCards("CUST-1001", null);

        assertEquals(1, result.size());
        verify(creditCardRepository).findByCustomerId("CUST-1001");
    }

    @Test
    void listCards_ByAccountId_FiltersByAccountId() {
        UUID accountId = UUID.randomUUID();
        CreditCard card = CreditCard.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .status(CardStatus.ACTIVE)
                .creditLimit(new BigDecimal("2000.00"))
                .outstandingBalance(BigDecimal.ZERO)
                .build();

        when(creditCardRepository.findByAccountId(accountId)).thenReturn(List.of(card));

        List<CardSummaryResponse> result = listCardsService.listCards(null, accountId);

        assertEquals(1, result.size());
        verify(creditCardRepository).findByAccountId(accountId);
    }

    @Test
    void listCards_NoFilters_ReturnsAllCards() {
        when(creditCardRepository.findAll()).thenReturn(List.of());

        List<CardSummaryResponse> result = listCardsService.listCards(null, null);

        assertEquals(0, result.size());
        verify(creditCardRepository).findAll();
    }
}
