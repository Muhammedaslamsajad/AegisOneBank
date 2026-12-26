package com.aegisone.insurance.common.event;

import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsurancePolicy;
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
public class InsuranceEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${aegisone.kafka.topics.insurance-events:" + InsuranceConstants.TOPIC_INSURANCE_EVENTS + "}")
    private String insuranceEventsTopic;

    public void publishPolicyEvent(InsuranceEventType eventType, InsurancePolicy policy) {
        InsurancePolicyEvent event = InsurancePolicyEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType(eventType)
                .policyId(policy.getId())
                .policyNumber(policy.getPolicyNumber())
                .productId(policy.getProductId())
                .category(policy.getCategory())
                .accountId(policy.getAccountId())
                .customerId(policy.getCustomerId())
                .status(policy.getStatus())
                .coverageAmount(policy.getCoverageAmount())
                .deductibleAmount(policy.getDeductibleAmount())
                .calculatedPremium(policy.getCalculatedPremium())
                .paymentFrequency(policy.getPaymentFrequency())
                .startDate(policy.getStartDate())
                .endDate(policy.getEndDate())
                .timestamp(Instant.now())
                .build();

        String topic = insuranceEventsTopic != null ? insuranceEventsTopic : InsuranceConstants.TOPIC_INSURANCE_EVENTS;
        String key = policy.getId() != null ? policy.getId().toString() : policy.getPolicyNumber();
        log.info("Publishing {} for policyId={} to topic={}", eventType, policy.getId(), topic);
        kafkaTemplate.send(topic, key, event);
    }
}
