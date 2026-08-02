package com.apipulse.backend.repository;

import com.apipulse.backend.entity.ApiEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiEventRepository extends JpaRepository<ApiEvent, Long> {

}