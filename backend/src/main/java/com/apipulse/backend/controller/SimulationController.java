package com.apipulse.backend.controller;

import com.apipulse.backend.simulation.TrafficSimulationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    private final TrafficSimulationService trafficSimulationService;

    public SimulationController(TrafficSimulationService trafficSimulationService) {
        this.trafficSimulationService = trafficSimulationService;
    }

    @PostMapping("/run")
    public String runSimulation() {
        trafficSimulationService.runSimulation();
        return "Traffic simulation completed successfully.";
    }
}