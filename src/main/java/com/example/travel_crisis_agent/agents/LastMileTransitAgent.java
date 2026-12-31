package com.example.travel_crisis_agent.agents;

import com.example.travel_crisis_agent.dto.LastMileOption;
import com.example.travel_crisis_agent.dto.TravelPreference;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class LastMileTransitAgent {
    private static final int MAX_LAST_MILE_KM = 300;
    private static final int AIRPORT_EXIT_BUFFER_MINUTES = 15;

    public List<LastMileOption> findPostFlightOptions(
            String arrivalAirport,
            String finalDestination,
            Integer distanceKm,
            LocalDateTime landingTime,
            LocalDateTime mustArriveBy,
            TravelPreference preference
    ) {
        if (distanceKm == null || distanceKm <= 0 || distanceKm > MAX_LAST_MILE_KM) {
            return List.of(); // Handled by flight layer only when > 300 km
        }

        TravelPreference activePref = (preference != null) ? preference : TravelPreference.FASTEST;
        LocalDateTime exitTime = landingTime.plusMinutes(AIRPORT_EXIT_BUFFER_MINUTES);

        List<LastMileOption> rawOptions = buildMockOptionsByDistance(arrivalAirport, finalDestination, distanceKm);

        List<LastMileOption> evaluated = rawOptions.stream()
                .map(opt -> {
                    boolean catchable = (mustArriveBy == null)
                            || !exitTime.plusMinutes(opt.totalDoorToDoorMinutes()).isAfter(mustArriveBy);
                    return new LastMileOption(
                            opt.mode(),
                            opt.provider(),
                            opt.routeDetails(),
                            opt.distanceKm(),
                            opt.bookingWaitMinutes(),
                            opt.pickupWalkMinutes(),
                            opt.journeyMinutes(),
                            opt.dropoffWalkMinutes(),
                            opt.costInr(),
                            opt.comfortScore(),
                            catchable,
                            catchable ? opt.recommendationTag() : "TOO LATE for cutoff"
                    );
                })
                .toList();

        Comparator<LastMileOption> prefComparator = switch (activePref) {
            case FASTEST -> Comparator.comparingInt(LastMileOption::totalDoorToDoorMinutes);
            case AFFORDABLE -> Comparator.comparingInt(LastMileOption::costInr)
                    .thenComparingInt(LastMileOption::totalDoorToDoorMinutes);
            case COMFORT -> Comparator.comparingInt(LastMileOption::comfortScore).reversed()
                    .thenComparingInt(LastMileOption::totalDoorToDoorMinutes);
        };

        return evaluated.stream()
                .sorted(Comparator.comparing(LastMileOption::isCatchable).reversed().thenComparing(prefComparator))
                .toList();
    }

    private List<LastMileOption> buildMockOptionsByDistance(String origin, String destination, int km) {
        String route = origin + " -> " + destination;

        if (km <= 15) {
            return List.of(
                    new LastMileOption("RAPIDO_BIKE", "Rapido", route, km, 3, 5, Math.max(10, km * 2), 0, Math.max(40, km * 8), 2, true, "Fastest in city traffic"),
                    new LastMileOption("METRO", "Metro Rail", route, km, 4, 8, Math.max(12, km * 2), 8, Math.max(20, km * 3), 4, true, "Best value & predictable"),
                    new LastMileOption("CAB", "AC Cab / Uber", route + " (Direct)", km, 4, 7, Math.max(12, km * 3), 0, Math.max(150, km * 22), 5, true, "Highest comfort, direct drop")
            );
        }

        if (km <= 60) {
            return List.of(
                    new LastMileOption("RAPIDO_BIKE", "Rapido", route, km, 4, 6, (int) (km * 0.9), 0, km * 5, 2, true, "Fastest point-to-point"),
                    new LastMileOption("METRO", "Metro Rail", route, km, 5, 12, (int) (km * 0.8), 10, Math.max(40, km * 2), 4, true, "Most affordable"),
                    new LastMileOption("CAB", "AC Cab / Uber", route + " (Direct)", km, 5, 8, km, 0, km * 22, 5, true, "Highest comfort, direct drop"),
                    new LastMileOption("BUS", "AC Airport Bus", route, km, 5, 15, (int) (km * 1.4), 10, Math.max(120, km * 5), 3, true, "Budget shuttle")
            );
        }

        // 61 km to 300 km regional leg
        return List.of(
                new LastMileOption("TRAIN", "IRCTC Express", origin + " Station -> " + destination, km, 10, 25, (int) (km * 0.9), 15, Math.max(120, km * 2), 4, true, "Best regional balance"),
                new LastMileOption("BUS", "AC Express Bus", route, km, 8, 20, (int) (km * 1.25), 10, Math.max(200, km * 3), 3, true, "Affordable intercity"),
                new LastMileOption("CAB", "Outstation AC Cab", route + " (Direct)", km, 10, 15, (int) (km * 1.1), 0, km * 16, 5, true, "Door-to-door comfort")
        );
    }
}
