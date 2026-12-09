package com.example.travel_crisis_agent.dto;

import java.util.List;

public record TripState(
        String tripId,
        String status,
        String passengerName,
        String hotelEmail,
        String airlineName,
        String leg1Flight,
        String leg1Destination,
        String newArrivalTime,
        String leg2Flight,
        String leg2Destination,
        String leg2DepartureTime,
        String ticketType,
        int delayMinutes,
        List<FlightOption> foundFlights,
        PolicyEntitlement policyRules,
        ConciergeProposal proposal
) {}