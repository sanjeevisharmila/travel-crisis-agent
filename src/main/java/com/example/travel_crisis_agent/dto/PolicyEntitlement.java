package com.example.travel_crisis_agent.dto;

public record PolicyEntitlement(
        boolean freeRebookingEligible,
        String allowedAirline,
        int mealVoucherInr,
        String ruleSummary
) {}
