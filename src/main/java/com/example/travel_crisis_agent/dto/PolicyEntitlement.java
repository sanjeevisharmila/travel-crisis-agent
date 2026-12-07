package com.travel.crisis.dto;

public record PolicyEntitlement(
        boolean freeRebookingEligible,
        String allowedAirline,
        int mealVoucherInr,
        String ruleSummary
) {}
