package com.apipulse.backend.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.apipulse.backend.dto.ApiEventMessage;

@Service
public class ApiEventProducer {

    private static final String TOPIC = "api-events";

    private final KafkaTemplate<String, ApiEventMessage> kafkaTemplate;

    public ApiEventProducer(KafkaTemplate<String, ApiEventMessage> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(ApiEventMessage message) {
        kafkaTemplate.send(TOPIC, message);
    }
}