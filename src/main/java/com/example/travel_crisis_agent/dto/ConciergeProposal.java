package com.travel.crisis.dto;

public record ConciergeProposal(
        String recommendedFlightNumber,
        int finalCostInr,
        String userAlertMessage,
        String draftedHotelEmail
) {}