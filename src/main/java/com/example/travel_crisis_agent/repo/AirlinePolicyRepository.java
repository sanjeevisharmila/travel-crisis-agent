package com.example.travel_crisis_agent.repo;

import com.example.travel_crisis_agent.entity.AirlinePolicyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AirlinePolicyRepository extends JpaRepository<AirlinePolicyEntity,Long> {
    Optional<AirlinePolicyEntity> findFirstByAirlineNameIgnoreCaseAndTicketTypeIgnoreCase(
            String airlineName, String ticketType
    );
}
