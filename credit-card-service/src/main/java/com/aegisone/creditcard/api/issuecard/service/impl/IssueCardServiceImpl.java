package com.aegisone.creditcard.api.issuecard.service.impl;

import com.aegisone.creditcard.api.issuecard.dto.IssueCardRequest;
import com.aegisone.creditcard.api.issuecard.dto.IssueCardResponse;
import com.aegisone.creditcard.api.issuecard.helper.IssueCardHelper;
import com.aegisone.creditcard.api.issuecard.service.IssueCardService;
import com.aegisone.creditcard.common.client.CoreBankingAccountResponse;
import com.aegisone.creditcard.common.client.CoreBankingClient;
import com.aegisone.creditcard.common.entity.CreditCard;
import com.aegisone.creditcard.common.event.CreditCardEventProducer;
import com.aegisone.creditcard.common.event.CreditCardEventType;
import com.aegisone.creditcard.common.repository.CreditCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IssueCardServiceImpl implements IssueCardService {

    private final CreditCardRepository creditCardRepository;
    private final CoreBankingClient coreBankingClient;
    private final IssueCardHelper issueCardHelper;
    private final CreditCardEventProducer creditCardEventProducer;

    @Override
    @Transactional
    public IssueCardResponse issueCard(IssueCardRequest request) {
        CoreBankingAccountResponse account = coreBankingClient.getAccount(request.getAccountId());
        issueCardHelper.validateLinkedAccount(account, request.getCustomerId());

        CreditCard card = issueCardHelper.toEntity(request);
        CreditCard savedCard = creditCardRepository.save(card);

        creditCardEventProducer.publishCardEvent(CreditCardEventType.CARD_ISSUED, savedCard);
        return issueCardHelper.toResponse(savedCard);
    }
}
