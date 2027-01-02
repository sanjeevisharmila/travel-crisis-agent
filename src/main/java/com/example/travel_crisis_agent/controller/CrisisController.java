package com.example.travel_crisis_agent.controller;

import com.example.travel_crisis_agent.agents.LastMileTransitAgent;
import com.example.travel_crisis_agent.dto.LastMileOption;
import com.example.travel_crisis_agent.dto.TravelPreference;
import com.example.travel_crisis_agent.dto.TripState;
import com.example.travel_crisis_agent.orchestrator.CrisisOrchestrator;
import com.example.travel_crisis_agent.repo.RedisTripStateStore;
import com.example.travel_crisis_agent.repo.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.stringtemplate.v4.ST;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/trips")
public class CrisisController {

    private final CrisisOrchestrator orchestrator;
    private final TripRepository tripRepository;
    private final RedisTripStateStore redisStore;
    private final LastMileTransitAgent lastMileTransitAgent;

    public record SelectLastMileRequest(
            TravelPreference preference,
            LastMileOption selectedOption
    ) {}

    public record FlightDelayWebhookEvent(
            String tripId,
            String flightNumber,
            int delayMinutes,
            String status
    ) {}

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

    @PostMapping("/webhooks/flight-delay")
    public ResponseEntity<Map<String, Object>> onFlightDelayWebhook(
            @RequestHeader(value = "X-Webhook-Secret", required = false) String incomingSecret,
            @RequestBody FlightDelayWebhookEvent event
    ) {
        if (!"local-demo-secret".equals(incomingSecret)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Invalid or missing X-Webhook-Secret header"));
        }

        if (event.tripId() == null || event.tripId().isBlank() || event.delayMinutes() <= 0) {
            return ResponseEntity.ok(Map.of("accepted", false, "message", "No actionable delay"));
        }

        Thread.startVirtualThread(() -> {
            System.out.println("[WEBHOOK] Delay event received for " + event.tripId()
                    + " (" + event.flightNumber() + ", +" + event.delayMinutes() + " mins)");
            orchestrator.processDelayAlert(event.tripId(), event.delayMinutes());
        });

        return ResponseEntity.accepted().body(Map.of(
                "accepted", true,
                "tripId", event.tripId(),
                "delayMinutes", event.delayMinutes()
        ));
    }
    @PostMapping("/{tripId}/confirm")
    public ResponseEntity<TripState> confirmRebooking(
            @PathVariable String tripId,
            @RequestParam(required = false) String flightNumber) {
        return ResponseEntity.ok(orchestrator.confirmAndExecute(tripId, flightNumber));
    }

    // 1. Single preference endpoint (query param -> DB preference -> FASTEST)
    @GetMapping("/{tripId}/last-mile")
    public ResponseEntity<List<LastMileOption>> getLastMileOptions(
            @PathVariable String tripId,
            @RequestParam(required = false) TravelPreference preference
    ) {
        return tripRepository.findById(tripId)
                .map(trip -> {
                    TravelPreference effectivePref = (preference != null)
                            ? preference
                            : (trip.getTravelPreference() != null ? trip.getTravelPreference() : TravelPreference.FASTEST);

                    LocalDateTime landingTime = trip.getLeg1ScheduledArrival() != null
                            ? trip.getLeg1ScheduledArrival()
                            : LocalDateTime.now();

                    List<LastMileOption> options = lastMileTransitAgent.findPostFlightOptions(
                            trip.getLeg2Destination(),
                            trip.getFinalDestination(),
                            trip.getLastMileDistanceKm(),
                            landingTime,
                            trip.getMustArriveBy(),
                            effectivePref
                    );
                    return ResponseEntity.ok(options);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 2. Compare ALL 3 categories side-by-side (Normal/Fastest, Affordable, Comfort)
    @GetMapping("/{tripId}/last-mile/all")
    public ResponseEntity<?> getAllLastMileCategories(
            @PathVariable String tripId
    ) {
        return tripRepository.findById(tripId)
                .map(trip -> {
                    LocalDateTime landingTime = trip.getLeg1ScheduledArrival() != null
                            ? trip.getLeg1ScheduledArrival()
                            : LocalDateTime.now();

                    Map<TravelPreference, List<LastMileOption>> grouped = Map.of(
                            TravelPreference.FASTEST, lastMileTransitAgent.findPostFlightOptions(
                                    trip.getLeg2Destination(), trip.getFinalDestination(),
                                    trip.getLastMileDistanceKm(), landingTime, trip.getMustArriveBy(),
                                    TravelPreference.FASTEST
                            ),
                            TravelPreference.AFFORDABLE, lastMileTransitAgent.findPostFlightOptions(
                                    trip.getLeg2Destination(), trip.getFinalDestination(),
                                    trip.getLastMileDistanceKm(), landingTime, trip.getMustArriveBy(),
                                    TravelPreference.AFFORDABLE
                            ),
                            TravelPreference.COMFORT, lastMileTransitAgent.findPostFlightOptions(
                                    trip.getLeg2Destination(), trip.getFinalDestination(),
                                    trip.getLastMileDistanceKm(), landingTime, trip.getMustArriveBy(),
                                    TravelPreference.COMFORT
                            )
                    );
                    return ResponseEntity.ok(grouped);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 3. Traveler selects an option -> save choice & trigger next process
    @PostMapping("/{tripId}/last-mile/select")
    public ResponseEntity<?> selectLastMileOption(
            @PathVariable String tripId,
            @RequestBody SelectLastMileRequest request
    ) {
        return tripRepository.findById(tripId)
                .map(trip -> {
                    trip.setTravelPreference(request.preference());
                    tripRepository.save(trip);

                    return ResponseEntity.ok(Map.of(
                            "tripId", tripId,
                            "status", "CONFIRMED",
                            "selectedPreference", request.preference(),
                            "selectedOption", request.selectedOption(),
                            "nextStep", "Proceeding to booking & airport exit guide"
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}