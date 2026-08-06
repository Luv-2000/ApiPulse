package com.apipulse.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.apipulse.backend.entity.Incident;
import com.apipulse.backend.repository.IncidentRepository;
import com.apipulse.backend.service.IncidentDetectionService;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentDetectionService incidentDetectionService;
    private final IncidentRepository incidentRepository;

    public IncidentController(
            IncidentDetectionService incidentDetectionService,
            IncidentRepository incidentRepository) {

        this.incidentDetectionService = incidentDetectionService;
        this.incidentRepository = incidentRepository;
    }

    @PostMapping("/detect")
    public String detectIncidents() {

        incidentDetectionService.detectIncidents();

        return "Incident detection completed.";
    }

    @GetMapping
    public List<Incident> getIncidents() {

        return incidentRepository.findAll();
    }
}