package com.aegisone.corebanking.common.event;

import com.aegisone.corebanking.common.constant.AccountConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${aegisone.kafka.topics.account-events:" + AccountConstants.TOPIC_ACCOUNT_EVENTS + "}")
    private String accountEventsTopic;

    public void publishAccountCreated(AccountCreatedEvent event) {
        String topic = accountEventsTopic != null ? accountEventsTopic : AccountConstants.TOPIC_ACCOUNT_EVENTS;
        String key = event.getAccountId() != null ? event.getAccountId().toString() : event.getAccountNumber();
        log.info("Publishing AccountCreatedEvent for accountId={} to topic={}", event.getAccountId(), topic);
        kafkaTemplate.send(topic, key, event);
    }

    public void publishMoneyDepositedEvent(MoneyDepositedEvent event) {
        String topic = accountEventsTopic != null ? accountEventsTopic : AccountConstants.TOPIC_ACCOUNT_EVENTS;
        String key = event.getAccountId() != null ? event.getAccountId().toString() : event.getTransactionId().toString();
        log.info("Publishing MoneyDepositedEvent for accountId={}, transactionId={} to topic={}",
                event.getAccountId(), event.getTransactionId(), topic);
        kafkaTemplate.send(topic, key, event);
    }
}
