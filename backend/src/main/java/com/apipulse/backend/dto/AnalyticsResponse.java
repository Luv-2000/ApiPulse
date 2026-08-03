package com.apipulse.backend.dto;

public class AnalyticsResponse {

    private String serviceName;
    private long requestCount;
    private double averageLatency;
    private double errorRate;

    public AnalyticsResponse() {
    }

    public AnalyticsResponse(String serviceName,
                             long requestCount,
                             double averageLatency,
                             double errorRate) {
        this.serviceName = serviceName;
        this.requestCount = requestCount;
        this.averageLatency = averageLatency;
        this.errorRate = errorRate;
    }

    public String getServiceName() {
        return serviceName;
    }

    public long getRequestCount() {
        return requestCount;
    }

    public double getAverageLatency() {
        return averageLatency;
    }

    public double getErrorRate() {
        return errorRate;
    }
}