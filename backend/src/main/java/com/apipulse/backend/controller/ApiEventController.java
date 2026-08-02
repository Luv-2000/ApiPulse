package com.apipulse.backend.controller;

import com.apipulse.backend.entity.ApiEvent;
import com.apipulse.backend.service.ApiEventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class ApiEventController {

    private final ApiEventService service;

    public ApiEventController(ApiEventService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApiEvent> getAllEvents() {
        return service.getAllEvents();
    }
}