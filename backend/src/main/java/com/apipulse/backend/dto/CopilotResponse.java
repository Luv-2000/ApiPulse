package com.apipulse.backend.dto;

public class CopilotResponse {

    private String summary;
    private String severity;
    private String recommendation;

    public CopilotResponse() {
    }

    public CopilotResponse(String summary,
            String severity,
            String recommendation) {
        this.summary = summary;
        this.severity = severity;
        this.recommendation = recommendation;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }
}