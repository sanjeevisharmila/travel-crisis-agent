package com.example.travel_crisis_agent.agents;

import com.example.travel_crisis_agent.dto.ConciergeProposal;
import com.example.travel_crisis_agent.dto.FlightOption;
import com.example.travel_crisis_agent.dto.PolicyEntitlement;
import com.example.travel_crisis_agent.entity.TripEntity;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConciergeAgent {
    private final ChatClient chatClient;

    public ConciergeAgent(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("""
                You are the Travel Concierge Manager Agent.
                Review the available replacement flights and the passenger's policy entitlements.
                1. If freeRebookingEligible is true and a flight on allowedAirline exists, recommend that flight and set finalCostInr to 0.
                2. If NO free flight is available, recommend the lowest-priced option as a default, set finalCostInr to its priceInInr, and concisely list the available flight choices (flight number, departure time, and price) in passengerNotification.
                3. Draft a brief, polite late check-in email (3-4 sentences max) to the passenger's hotel mentioning the airline delay and upcoming rebooking.
                4. Keep all string fields concise and return ONLY valid JSON with no markdown code fences.
                """)
                .build();
    }

    public ConciergeProposal createProposal(TripEntity trip, List<FlightOption> options, PolicyEntitlement rules) {
        String prompt = """
        Passenger: %s | Hotel Email: %s | Airline: %s (%s)
        Arrival Hub: %s (Scheduled: %s) | Missed Flight: %s to %s
        Available Flights: %s
        Policy Entitlements: %s
        """.formatted(
                trip.getPassengerName(),
                trip.getHotelEmail(),
                trip.getAirlineName(),
                trip.getTicketType(),
                trip.getLeg1Destination(),
                trip.getLeg1ScheduledArrival(),
                trip.getLeg2Flight(),
                trip.getLeg2Destination(),
                options,
                rules
        );

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(ConciergeProposal.class);
    }
}