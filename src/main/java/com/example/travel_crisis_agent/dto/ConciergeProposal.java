package com.example.travel_crisis_agent.dto;

public record ConciergeProposal(
        String recommendedFlightNumber,
        int finalCostInr,
        String userAlertMessage,
        String draftedHotelEmail
) {}