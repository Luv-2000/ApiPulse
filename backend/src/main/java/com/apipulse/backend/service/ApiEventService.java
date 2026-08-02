package com.apipulse.backend.service;

import com.apipulse.backend.entity.ApiEvent;
import com.apipulse.backend.repository.ApiEventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApiEventService {

    private final ApiEventRepository repository;

    public ApiEventService(ApiEventRepository repository) {
        this.repository = repository;
    }

    public ApiEvent save(ApiEvent event) {
        return repository.save(event);
    }

    public List<ApiEvent> getAllEvents() {
        return repository.findAll();
    }

    public void deleteAllEvents() {
        repository.deleteAll();
    }
}