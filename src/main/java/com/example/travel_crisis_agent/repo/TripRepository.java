package com.example.travel_crisis_agent.repo;

import com.example.travel_crisis_agent.entity.TripEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TripRepository extends JpaRepository<TripEntity,String> {
    List<TripEntity> findByStatus(String status);
}
