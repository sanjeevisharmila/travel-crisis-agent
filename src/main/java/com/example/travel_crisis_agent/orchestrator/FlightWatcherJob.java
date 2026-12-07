package com.example.travel_crisis_agent.orchestrator;

import com.example.travel_crisis_agent.entity.TripEntity;
import com.example.travel_crisis_agent.repo.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FlightWatcherJob {
    private final TripRepository tripRepository;
    private final CrisisOrchestrator orchestrator;

    @Scheduled(fixedRate = 120000)
    public void monitorActiveTrips() {
        List<TripEntity> activeTrips = tripRepository.findByStatus("MONITORING");

        for (TripEntity trip : activeTrips) {
            int liveDelayMinutes = fetchLiveFlightDelayFromAirlineApi(trip.getLeg1Flight());

            if (liveDelayMinutes > 0) {
                System.out.println("[AUTO-WATCHER] Detected " + liveDelayMinutes + "m delay on " + trip.getLeg1Flight());
                orchestrator.processDelayAlert(trip.getTripId(), liveDelayMinutes);
            }
        }
    }

    private int fetchLiveFlightDelayFromAirlineApi(String flightNumber) {
        return 0;
    }
}
