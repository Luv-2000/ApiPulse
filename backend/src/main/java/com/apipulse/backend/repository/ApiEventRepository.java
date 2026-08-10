package com.apipulse.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apipulse.backend.entity.ApiEvent;

public interface ApiEventRepository extends JpaRepository<ApiEvent, Long> {
    List<ApiEvent> findByServiceName(String serviceName);
}