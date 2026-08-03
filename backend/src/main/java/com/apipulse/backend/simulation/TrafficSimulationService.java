package com.apipulse.backend.simulation;

import java.time.Instant;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.apipulse.backend.dto.ApiEventMessage;
import com.apipulse.backend.kafka.ApiEventProducer;

@Service
public class TrafficSimulationService {

    private final ApiEventProducer producer;
    private final Random random = new Random();

    public TrafficSimulationService(ApiEventProducer producer) {
        this.producer = producer;
    }

    public void runSimulation() {

        for (int i = 0; i < 200; i++) {

            ApiEventMessage message = new ApiEventMessage();

            if (i < 120) {
                message.setServiceName("order-service");
                message.setEndpoint("POST /orders");
                message.setLatencyMs(80 + random.nextInt(120));
                message.setStatusCode(200);
            } else {
                message.setServiceName("payment-service");
                message.setEndpoint("POST /payments");

                if (random.nextInt(100) < 20) {
                    message.setStatusCode(500);
                    message.setLatencyMs(700 + random.nextInt(400));
                } else {
                    message.setStatusCode(200);
                    message.setLatencyMs(250 + random.nextInt(350));
                }
            }

            message.setTimestamp(Instant.now());

            producer.publish(message);
        }
    }
}