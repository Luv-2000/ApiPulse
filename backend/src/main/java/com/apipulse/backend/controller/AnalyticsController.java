package com.apipulse.backend.controller;

import com.apipulse.backend.dto.AnalyticsResponse;
import com.apipulse.backend.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/api/analytics")
    public List<AnalyticsResponse> getAnalytics() {
        return analyticsService.getAnalytics();
    }
}