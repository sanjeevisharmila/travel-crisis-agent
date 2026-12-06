package com.example.travel_crisis_agent.dto;

import lombok.Data;

@Data
public class PolicyEntitlement {
    boolean freeRebookingEligible;
    String allowedAirline;
    int mealVoucherInr;
    String ruleSummary;
}
