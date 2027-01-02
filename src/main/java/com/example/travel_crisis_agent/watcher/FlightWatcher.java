package com.example.travel_crisis_agent.watcher;

import com.example.travel_crisis_agent.entity.TripEntity;
import com.example.travel_crisis_agent.repo.TripRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "app.watcher.enabled", havingValue = "true", matchIfMissing = true)
public class FlightWatcher {
    private final TripRepository tripRepository;
    private final LiveFlightApiClient liveFlightApiClient;
    private final RestClient restClient = RestClient.create();

    public FlightWatcher(TripRepository tripRepository,
                         LiveFlightApiClient liveFlightApiClient) {
        this.tripRepository = tripRepository;
        this.liveFlightApiClient = liveFlightApiClient;
    }

    @Scheduled(initialDelay = 5000, fixedDelayString = "${app.watcher.poll-interval-ms:300000}")
    public void monitorScheduledTrips() {
        List<TripEntity> scheduledTrips = tripRepository.findByStatus("SCHEDULED");
        if (scheduledTrips.isEmpty()) {
            System.out.println("[WATCHER] No SCHEDULED trips found.");
            return;
        }

        for (TripEntity trip : scheduledTrips) {
            int delayMinutes = liveFlightApiClient.fetchArrivalDelayMinutes(trip.getLeg1Flight());

            System.out.println("[WATCHER] Checked " + trip.getTripId()
                    + " (" + trip.getLeg1Flight() + ") -> delay: " + delayMinutes + " mins");
            if (delayMinutes > 0) {
                LocalTime estimatedArrival = trip.getLeg1ScheduledArrival()
                        .toLocalTime()
                        .plusMinutes(delayMinutes);
                LocalTime leg2Departure = trip.getLeg2ScheduledDeparture().toLocalTime();

                if (!estimatedArrival.isBefore(leg2Departure)) {
                    System.out.println("[WATCHER] Missed connection detected for " + trip.getTripId()
                            + " (" + trip.getLeg1Flight() + " delayed by " + delayMinutes
                            + " mins, new arrival: " + estimatedArrival + ")");

                    fireDelayWebhook(trip.getTripId(), trip.getLeg1Flight(), delayMinutes);
                }
                else {
                    System.out.println("[WATCHER] Delay too small to miss connection (new arrival: "
                            + estimatedArrival + " < leg2 departure: " + leg2Departure + ")");
                }
            }
        }
    }

    private void fireDelayWebhook(String tripId, String flightNumber, int delayMinutes) {
        Map<String, Object> payload = Map.of(
                "tripId", tripId,
                "flightNumber", flightNumber != null ? flightNumber : "UNKNOWN",
                "delayMinutes", delayMinutes,
                "status", "DELAYED"
        );

        try {
            restClient.post()
                    .uri("http://localhost:8080/api/trips/webhooks/flight-delay")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Webhook-Secret", "local-demo-secret")
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            System.out.println("[AUTO-WEBHOOK] Fired delay webhook for " + tripId
                    + " (" + flightNumber + ", +" + delayMinutes + " mins)");
        } catch (Exception e) {
            System.err.println("[AUTO-WEBHOOK] Failed to send webhook for " + tripId + ": " + e.getMessage());
        }
    }
}