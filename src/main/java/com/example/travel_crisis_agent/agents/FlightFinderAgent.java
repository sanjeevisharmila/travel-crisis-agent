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

    public FlightFinderAgent(ChatClient.Builder builder, FlightSearchTools flightSearchTools) {
        this.chatClient = builder
                .defaultSystem("""
                You are a Flight Rebooking Specialist Agent.
                Your ONLY job is to find later connecting flights using the searchLaterFlights tool.
                Ensure at least 90 minutes buffer after the passenger's new arrival time.
                Return ONLY the structured list of available flights.
                """)
                .defaultTools(flightSearchTools)
                .build();
    }

    public List<FlightOption> findAlternatives(String origin, String destination, String newArrivalTime) {
        return chatClient.prompt()
                .user("Passenger lands in " + origin + " at " + newArrivalTime +
                        ". Find flights from " + origin + " to " + destination + " departing at least 90 minutes later.")
                .call()
                .entity(new ParameterizedTypeReference<List<FlightOption>>() {});
    }
}
