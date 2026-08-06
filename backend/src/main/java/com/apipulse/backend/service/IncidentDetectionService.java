package com.apipulse.backend.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.apipulse.backend.dto.AnalyticsResponse;
import com.apipulse.backend.entity.Incident;
import com.apipulse.backend.repository.IncidentRepository;

@Service
public class IncidentDetectionService {

    private final AnalyticsService analyticsService;
    private final IncidentRepository incidentRepository;

    public IncidentDetectionService(
            AnalyticsService analyticsService,
            IncidentRepository incidentRepository) {

        this.analyticsService = analyticsService;
        this.incidentRepository = incidentRepository;
    }

    public void detectIncidents() {

        incidentRepository.deleteAll();

        List<AnalyticsResponse> analytics = analyticsService.getAnalytics();

        for (AnalyticsResponse response : analytics) {

            if (response.getAverageLatency() > 500) {

                Incident incident = new Incident();

                incident.setServiceName(response.getServiceName());
                incident.setType("HIGH_LATENCY");
                incident.setSeverity("HIGH");
                incident.setDescription(
                        "Average latency exceeded 500 ms");
                incident.setResolved(false);
                incident.setCreatedAt(Instant.now());

                incidentRepository.save(incident);
            }

            if (response.getErrorRate() > 10) {

                Incident incident = new Incident();

                incident.setServiceName(response.getServiceName());
                incident.setType("HIGH_ERROR_RATE");
                incident.setSeverity("HIGH");
                incident.setDescription(
                        "Error rate exceeded 10%");
                incident.setResolved(false);
                incident.setCreatedAt(Instant.now());

                incidentRepository.save(incident);
            }
        }
    }
}