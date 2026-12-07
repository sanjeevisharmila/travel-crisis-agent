package com.example.travel_crisis_agent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlightSearchTools {
    @Tool(description = "Search available evening flights between two airports after a given arrival time (HH:mm).")
    public List<com.travel.crisis.dto.FlightOption> searchLaterFlights(
            @ToolParam(description = "Origin airport IATA code, e.g. DEL") String origin,
            @ToolParam(description = "Destination airport IATA code, e.g. LHR") String destination,
            @ToolParam(description = "Earliest departure time in HH:mm format") String earliestDeparture) {

        System.out.println("[TOOL: FlightSearch] Searching " + origin + " -> " + destination + " after " + earliestDeparture);

        return List.of(
                new com.travel.crisis.dto.FlightOption("AI-115", "Air India", "21:15", 12000, 4),
                new com.travel.crisis.dto.FlightOption("BA-256", "British Airways", "22:40", 18500, 2)
        );
    }
}
