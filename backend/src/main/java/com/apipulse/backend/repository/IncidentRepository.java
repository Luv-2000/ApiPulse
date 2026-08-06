package com.apipulse.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apipulse.backend.entity.Incident;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

}