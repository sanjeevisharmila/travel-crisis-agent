package com.example.travel_crisis_agent.watcher;

import com.example.travel_crisis_agent.entity.TripEntity;
import com.example.travel_crisis_agent.orchestrator.CrisisOrchestrator;
import com.example.travel_crisis_agent.repo.TripRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.watcher.enabled", havingValue = "true", matchIfMissing = true)
public class FlightWatcher {
    private final TripRepository tripRepository;
    private final CrisisOrchestrator orchestrator;
    private final LiveFlightApiClient liveFlightApiClient;

    public FlightWatcher(TripRepository tripRepository,
                         CrisisOrchestrator orchestrator,
                         LiveFlightApiClient liveFlightApiClient) {
        this.tripRepository = tripRepository;
        this.orchestrator = orchestrator;
        this.liveFlightApiClient = liveFlightApiClient;
    }

    @Scheduled(initialDelay = 5000, fixedDelayString = "${app.watcher.poll-interval-ms:300000}")
    public void monitorScheduledTrips() {
        List<TripEntity> scheduledTrips = tripRepository.findByStatus("SCHEDULED");
        if (scheduledTrips.isEmpty()) {
            return; // Zero API calls when no SCHEDULED trips exist
        }

        for (TripEntity trip : scheduledTrips) {
            int delayMinutes = liveFlightApiClient.fetchArrivalDelayMinutes(trip.getLeg1Flight());

            if (delayMinutes > 0) {
                LocalTime estimatedArrival = trip.getLeg1ScheduledArrival()
                        .toLocalTime()
                        .plusMinutes(delayMinutes);
                LocalTime leg2Departure = trip.getLeg2ScheduledDeparture().toLocalTime();

                if (!estimatedArrival.isBefore(leg2Departure)) {
                    System.out.println("[WATCHER] Missed connection detected for " + trip.getTripId()
                            + " (" + trip.getLeg1Flight() + " delayed by " + delayMinutes
                            + " mins, new arrival: " + estimatedArrival + ")");

                    orchestrator.processDelayAlert(trip.getTripId(), delayMinutes);
                }
            }
        }
    }
}
