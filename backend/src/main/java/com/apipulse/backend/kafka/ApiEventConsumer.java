package com.apipulse.backend.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.apipulse.backend.dto.ApiEventMessage;
import com.apipulse.backend.entity.ApiEvent;
import com.apipulse.backend.repository.ApiEventRepository;

@Service
public class ApiEventConsumer {

    private final ApiEventRepository repository;

    public ApiEventConsumer(ApiEventRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "api-events", groupId = "apipulse-group")
    public void consume(ApiEventMessage message) {

        ApiEvent event = new ApiEvent();

        event.setServiceName(message.getServiceName());
        event.setEndpoint(message.getEndpoint());
        event.setStatusCode(message.getStatusCode());
        event.setLatencyMs(message.getLatencyMs());
        event.setTimestamp(message.getTimestamp());

        repository.save(event);
    }
}