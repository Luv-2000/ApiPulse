package com.apipulse.backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.apipulse.backend.dto.AnalyticsResponse;
import com.apipulse.backend.entity.ApiEvent;
import com.apipulse.backend.repository.ApiEventRepository;

@Service
public class AnalyticsService {

    private final ApiEventRepository repository;

    public AnalyticsService(ApiEventRepository repository) {
        this.repository = repository;
    }

    public List<AnalyticsResponse> getAnalytics() {

        List<ApiEvent> events = repository.findAll();

        Map<String, List<ApiEvent>> groupedEvents = events.stream()
                .collect(Collectors.groupingBy(ApiEvent::getServiceName));

        List<AnalyticsResponse> response = new ArrayList<>();

        for (Map.Entry<String, List<ApiEvent>> entry : groupedEvents.entrySet()) {

            String serviceName = entry.getKey();
            List<ApiEvent> serviceEvents = entry.getValue();

            long requestCount = getRequestCount(serviceEvents);

            double averageLatency = calculateAverageLatency(serviceEvents);

            double errorRate = calculateErrorRate(serviceEvents);

            response.add(
                    new AnalyticsResponse(
                            serviceName,
                            requestCount,
                            averageLatency,
                            errorRate));
        }

        return response;
    }

    public AnalyticsResponse getServiceAnalytics(String serviceName) {

        List<ApiEvent> serviceEvents = repository.findByServiceName(serviceName);

        if (serviceEvents.isEmpty()) {
            return null;
        }

        long requestCount = getRequestCount(serviceEvents);

        double averageLatency = calculateAverageLatency(serviceEvents);

        double errorRate = calculateErrorRate(serviceEvents);

        return new AnalyticsResponse(
                serviceName,
                requestCount,
                averageLatency,
                errorRate);
    }

    public List<AnalyticsResponse> getFailingServices() {

        return getAnalytics().stream()
                .filter(analytics -> analytics.getErrorRate() > 0)
                .sorted((a, b) -> Double.compare(
                        b.getErrorRate(),
                        a.getErrorRate()))
                .toList();
    }

    private long getRequestCount(List<ApiEvent> events) {
        return events.size();
    }

    private double calculateAverageLatency(List<ApiEvent> events) {
        return events.stream()
                .mapToInt(ApiEvent::getLatencyMs)
                .average()
                .orElse(0);
    }

    private double calculateErrorRate(List<ApiEvent> events) {

        long failedRequests = events.stream()
                .filter(event -> event.getStatusCode() >= 400)
                .count();

        return (failedRequests * 100.0) / events.size();
    }
}
