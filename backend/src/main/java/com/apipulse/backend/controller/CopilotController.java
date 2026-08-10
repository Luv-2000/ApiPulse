package com.apipulse.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.apipulse.backend.dto.CopilotResponse;
import com.apipulse.backend.service.CopilotService;

@RestController
public class CopilotController {

    private final CopilotService copilotService;

    public CopilotController(CopilotService copilotService) {
        this.copilotService = copilotService;
    }

    @GetMapping("/api/copilot/analyze")
    public CopilotResponse analyze() {
        return copilotService.analyze();
    }
}