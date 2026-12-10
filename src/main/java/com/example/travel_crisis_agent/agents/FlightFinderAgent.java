package com.example.travel_crisis_agent.agents;

import com.example.travel_crisis_agent.dto.FlightOption;
import com.example.travel_crisis_agent.tools.FlightSearchTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightFinderAgent {
    private final ChatClient chatClient;
    private final FlightSearchTools flightSearchTools;

    public FlightFinderAgent(ChatClient.Builder builder, FlightSearchTools flightSearchTools) {
        this.flightSearchTools = flightSearchTools;
        this.chatClient = builder
                .defaultSystem("""
                You are a Flight Disruption Recovery Specialist Agent.
                Select and rank the best replacement flights strictly from the provided flight search results.
                Never invent flight numbers or times.
                """)
                .build();
    }

    public List<FlightOption> findAlternatives(String originAirport, String destinationAirport, String earliestDepartureTime) {
        var availableFlights = flightSearchTools.searchLaterFlights(originAirport, destinationAirport, earliestDepartureTime);

        return chatClient.prompt()
                .user("""
                Find and rank the best alternative flights for:
                - Route: %s -> %s
                - Earliest Departure Time: %s
                - Available Flight Search Results: %s
                """.formatted(originAirport, destinationAirport, earliestDepartureTime, availableFlights))
                .call()
                .entity(new ParameterizedTypeReference<List<FlightOption>>() {});
    }
}