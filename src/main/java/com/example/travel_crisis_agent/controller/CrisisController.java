package com.example.travel_crisis_agent.controller;

import com.example.travel_crisis_agent.dto.TripState;
import com.example.travel_crisis_agent.orchestrator.CrisisOrchestrator;
import com.example.travel_crisis_agent.repo.RedisTripStateStore;
import com.example.travel_crisis_agent.repo.TripRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/trips")
public class CrisisController {
    private final CrisisOrchestrator orchestrator;
    private final TripRepository tripRepository;
    private final RedisTripStateStore redisStore;

    @GetMapping("/{tripId}")
    public ResponseEntity<?> getTrip(@PathVariable String tripId) {
        return redisStore.findById(tripId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> tripRepository.findById(tripId)
                        .map(ResponseEntity::ok)
                        .orElse(ResponseEntity.notFound().build()));
    }

    @PostMapping("/{tripId}/delay")
    public TripState triggerDelay(@PathVariable String tripId, @RequestParam int delayMinutes) {
        return orchestrator.processDelayAlert(tripId, delayMinutes);
    }

    @PostMapping("/{tripId}/confirm")
    public ResponseEntity<TripState> confirmRebooking(
            @PathVariable String tripId,
            @RequestParam(required = false) String flightNumber) {
        return ResponseEntity.ok(orchestrator.confirmAndExecute(tripId, flightNumber));
    }
}
