package com.example.travel_crisis_agent.orchestrator;

import com.example.travel_crisis_agent.agents.ConciergeAgent;
import com.example.travel_crisis_agent.agents.FlightFinderAgent;
import com.example.travel_crisis_agent.agents.LastMileTransitAgent;
import com.example.travel_crisis_agent.agents.TicketRulesAgent;
import com.example.travel_crisis_agent.dto.*;
import com.example.travel_crisis_agent.entity.CrisisAuditLogEntity;
import com.example.travel_crisis_agent.entity.TripEntity;
import com.example.travel_crisis_agent.repo.CrisisAuditLogRepository;
import com.example.travel_crisis_agent.repo.RedisTripStateStore;
import com.example.travel_crisis_agent.repo.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
@Component
public class CrisisOrchestrator {
    private final TripRepository tripRepository;
    private final CrisisAuditLogRepository auditLogRepository;
    private final RedisTripStateStore redisStore;
    private final FlightFinderAgent flightFinderAgent;
    private final TicketRulesAgent ticketRulesAgent;
    private final ConciergeAgent conciergeAgent;
    private final LastMileTransitAgent lastMileTransitAgent;
    private final ObjectMapper objectMapper;

    @Transactional
    public TripState processDelayAlert(String tripId, int delayMinutes) {
        TripEntity trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));

        LocalDateTime newArrival = trip.getLeg1ScheduledArrival().plusMinutes(delayMinutes);
        if (!newArrival.plusMinutes(60).isAfter(trip.getLeg2ScheduledDeparture())) {
            throw new IllegalStateException("Layover is still sufficient; no crisis triggered.");
        }

        String formattedNewArrival = newArrival.format(DateTimeFormatter.ofPattern("HH:mm"));
        System.out.println("[WATCHER] Missed connection detected for " + tripId + ". New arrival: " + formattedNewArrival);

        CompletableFuture<List<FlightOption>> flightsFuture = CompletableFuture.supplyAsync(
                () -> flightFinderAgent.findAlternatives(trip.getLeg1Destination(), trip.getLeg2Destination(), formattedNewArrival)
        );

        CompletableFuture<PolicyEntitlement> policyFuture = CompletableFuture.supplyAsync(
                () -> ticketRulesAgent.evaluateRules(trip.getAirlineName(), trip.getTicketType(), delayMinutes)
        );

        CompletableFuture.allOf(flightsFuture, policyFuture).join();

        List<FlightOption> foundFlights = flightsFuture.join();
        PolicyEntitlement policyRules = policyFuture.join();
        List<LastMileOption> lastMileOptions = lastMileTransitAgent.findPostFlightOptions(
                trip.getLeg2Destination(),      // arrival airport
                trip.getFinalDestination(),     // final destination
                trip.getLastMileDistanceKm(),   // distance in km (<= 300)
                newArrival,                     // landing time
                trip.getMustArriveBy(),         // optional cutoff
                trip.getTravelPreference()      // FASTEST / AFFORDABLE / COMFORT
        );

        ConciergeProposal proposal = conciergeAgent.createProposal(trip, foundFlights, policyRules);

        TripState awaitingState = new TripState(
                trip.getTripId(),
                "AWAITING_APPROVAL",
                trip.getPassengerName(),
                trip.getHotelEmail(),
                trip.getAirlineName(),
                trip.getLeg1Flight(),
                trip.getLeg1Destination(),
                formattedNewArrival,
                trip.getLeg2Flight(),
                trip.getLeg2Destination(),
                trip.getLeg2ScheduledDeparture().format(DateTimeFormatter.ofPattern("HH:mm")),
                trip.getTicketType(),
                delayMinutes,
                foundFlights,
                policyRules,
                proposal
        );
        redisStore.save(awaitingState);

        trip.setStatus("AWAITING_APPROVAL");
        trip.setUpdatedAt(LocalDateTime.now());
        tripRepository.save(trip);

        saveAuditLog(tripId, delayMinutes, foundFlights, policyRules, proposal);

        return awaitingState;
    }

    @Transactional
    public TripState confirmAndExecute(String tripId, String selectedFlightNumber) {
        TripState activeState = redisStore.findById(tripId)
                .orElseThrow(() -> new IllegalStateException("No active crisis session in Redis for: " + tripId));

        if (!"AWAITING_APPROVAL".equals(activeState.status())) {
            throw new IllegalStateException("Trip is not awaiting approval.");
        }

        String chosenFlightNumber = (selectedFlightNumber != null && !selectedFlightNumber.isBlank())
                ? selectedFlightNumber
                : activeState.proposal().recommendedFlightNumber();

        FlightOption chosenOption = activeState.foundFlights().stream()
                .filter(f -> f.flightNumber().equalsIgnoreCase(chosenFlightNumber))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid flight selection: " + chosenFlightNumber));

        System.out.println("[ACTION: BOOKING] Rebooked " + activeState.passengerName()
                + " onto " + chosenOption.flightNumber() + " (₹" + chosenOption.priceInInr() + ")");
        System.out.println("[ACTION: EMAIL] Sent to " + activeState.hotelEmail()
                + " -> " + activeState.proposal().draftedHotelEmail());

        TripEntity trip = tripRepository.findById(tripId).orElseThrow();
        trip.setStatus("RESOLVED");
        trip.setConfirmedNewFlight(chosenOption.flightNumber());
        trip.setUpdatedAt(LocalDateTime.now());
        tripRepository.save(trip);

        auditLogRepository.findTopByTripIdOrderByCreatedAtDesc(tripId).ifPresent(log -> {
            log.setUserApproved(true);
            log.setApprovedAt(LocalDateTime.now());
            auditLogRepository.save(log);
        });

        redisStore.delete(tripId);

        return new TripState(
                activeState.tripId(),
                "RESOLVED",
                activeState.passengerName(),
                activeState.hotelEmail(),
                activeState.airlineName(),
                activeState.leg1Flight(),
                activeState.leg1Destination(),
                activeState.newArrivalTime(),
                chosenOption.flightNumber(),
                activeState.leg2Destination(),
                chosenOption.departureTime(),
                activeState.ticketType(),
                activeState.delayMinutes(),
                activeState.foundFlights(),
                activeState.policyRules(),
                activeState.proposal()
        );
    }

    private void saveAuditLog(String tripId, int delayMinutes, Object flights, Object policy, Object proposal) {
        try {
            auditLogRepository.save(CrisisAuditLogEntity.builder()
                    .tripId(tripId)
                    .detectedDelayMinutes(delayMinutes)
                    .flightFinderOutputJson(objectMapper.writeValueAsString(flights))
                    .policyAgentOutputJson(objectMapper.writeValueAsString(policy))
                    .conciergeProposalJson(objectMapper.writeValueAsString(proposal))
                    .userApproved(false)
                    .createdAt(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize audit log", e);
        }
    }

}
