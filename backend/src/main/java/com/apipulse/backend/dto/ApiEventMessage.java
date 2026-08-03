package com.apipulse.backend.dto;

import java.time.Instant;

public class ApiEventMessage {

    private String serviceName;
    private String endpoint;
    private Integer statusCode;
    private Integer latencyMs;
    private Instant timestamp;

    public ApiEventMessage() {
    }

    public ApiEventMessage(String serviceName,
            String endpoint,
            Integer statusCode,
            Integer latencyMs,
            Instant timestamp) {
        this.serviceName = serviceName;
        this.endpoint = endpoint;
        this.statusCode = statusCode;
        this.latencyMs = latencyMs;
        this.timestamp = timestamp;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public Integer getLatencyMs() {
        return latencyMs;
    }

    public void setLatencyMs(Integer latencyMs) {
        this.latencyMs = latencyMs;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}