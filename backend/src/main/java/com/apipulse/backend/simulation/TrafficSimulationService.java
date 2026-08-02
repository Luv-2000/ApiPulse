package com.apipulse.backend.simulation;

import com.apipulse.backend.entity.ApiEvent;
import com.apipulse.backend.service.ApiEventService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;

@Service
public class TrafficSimulationService {

    private final ApiEventService apiEventService;
    private final Random random = new Random();

    public TrafficSimulationService(ApiEventService apiEventService) {
        this.apiEventService = apiEventService;
    }

    public void runSimulation() {

        apiEventService.deleteAllEvents();

        for (int i = 0; i < 200; i++) {

            ApiEvent event = new ApiEvent();

            if (i < 120) {
                event.setServiceName("order-service");
                event.setEndpoint("POST /orders");
                event.setLatencyMs(80 + random.nextInt(120));
                event.setStatusCode(200);
            } else {
                event.setServiceName("payment-service");
                event.setEndpoint("POST /payments");

                if (random.nextInt(100) < 20) {
                    event.setStatusCode(500);
                    event.setLatencyMs(700 + random.nextInt(400));
                } else {
                    event.setStatusCode(200);
                    event.setLatencyMs(250 + random.nextInt(350));
                }
            }

            event.setTimestamp(Instant.now());

            apiEventService.save(event);
        }
    }
}