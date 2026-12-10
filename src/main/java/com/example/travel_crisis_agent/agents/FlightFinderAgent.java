package com.example.travel_crisis_agent.agents;

import com.example.travel_crisis_agent.dto.FlightOption;
import com.example.travel_crisis_agent.tools.FlightSearchTools;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightFinderAgent {
    private final FlightSearchTools flightSearchTools;

    public FlightFinderAgent(FlightSearchTools flightSearchTools) {
        this.flightSearchTools = flightSearchTools;
    }

    public List<FlightOption> findAlternatives(String originAirport, String destinationAirport, String earliestDepartureTime) {
        var availableFlights = flightSearchTools.searchLaterFlights(originAirport, destinationAirport, earliestDepartureTime);
        if (availableFlights == null || availableFlights.isEmpty()) {
            return List.of();
        }
        return availableFlights.stream()
                .limit(3)
                .toList();
    }
}