package com.example.travel_crisis_agent.repo;

import com.example.travel_crisis_agent.entity.CrisisAuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CrisisAuditLogRepository extends JpaRepository<CrisisAuditLogEntity,Long> {
    Optional<CrisisAuditLogEntity> findTopByTripIdOrderByCreatedAtDesc(String tripId);
}

