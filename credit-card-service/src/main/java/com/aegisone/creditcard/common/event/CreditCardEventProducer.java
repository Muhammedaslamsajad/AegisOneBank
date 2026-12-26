package com.aegisone.creditcard.common.event;

import com.aegisone.creditcard.common.constant.CreditCardConstants;
import com.aegisone.creditcard.common.entity.CreditCard;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreditCardEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${aegisone.kafka.topics.credit-card-events:" + CreditCardConstants.TOPIC_CREDIT_CARD_EVENTS + "}")
    private String creditCardEventsTopic;

    public void publishCardEvent(CreditCardEventType eventType, CreditCard card) {
        CreditCardEvent event = CreditCardEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType(eventType)
                .cardId(card.getId())
                .cardToken(card.getCardToken())
                .maskedCardNumber(card.getMaskedCardNumber())
                .accountId(card.getAccountId())
                .customerId(card.getCustomerId())
                .status(card.getStatus())
                .creditLimit(card.getCreditLimit())
                .availableLimit(card.getAvailableLimit())
                .dailySpendingLimit(card.getDailySpendingLimit())
                .timestamp(Instant.now())
                .build();

        String topic = creditCardEventsTopic != null ? creditCardEventsTopic : CreditCardConstants.TOPIC_CREDIT_CARD_EVENTS;
        String key = card.getId() != null ? card.getId().toString() : card.getCardToken().toString();
        log.info("Publishing {} for cardId={} to topic={}", eventType, card.getId(), topic);
        kafkaTemplate.send(topic, key, event);
    }
}
