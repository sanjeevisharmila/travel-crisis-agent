package com.example.travel_crisis_agent.agents;

import com.example.travel_crisis_agent.entity.TripEntity;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import com.travel.crisis.dto.PolicyEntitlement;
import com.travel.crisis.dto.FlightOption;
import java.util.List;

@Service
public class ConciergeAgent {
    private final ChatClient chatClient;

    public ConciergeAgent(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("""
                You are the Travel Concierge Manager Agent.
                Review the available replacement flights and the passenger's policy entitlements.
                1. Pick the flight that costs ₹0 (covered by free rebooking on the allowed airline) if available.
                2. Set finalCostInr to 0 if free rebooking applies, otherwise use the flight's priceInInr.
                3. Write a short, calm, clear mobile alert explaining the fix and meal voucher.
                4. Draft a polite late check-in email to the passenger's hotel.
                """)
                .build();
    }

    public com.travel.crisis.dto.ConciergeProposal createProposal(TripEntity trip, List<FlightOption> options, PolicyEntitlement rules) {
        String prompt = """
            Passenger: %s
            Missed Flight: %s (scheduled %s)
            Hotel Email: %s
            Available Flights: %s
            Policy Entitlements: %s
            """.formatted(
                trip.getPassengerName(),
                trip.getLeg2Flight(),
                trip.getLeg2ScheduledDeparture().toLocalTime(),
                trip.getHotelEmail(),
                options,
                rules
        );

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(com.travel.crisis.dto.ConciergeProposal.class);
    }
}
