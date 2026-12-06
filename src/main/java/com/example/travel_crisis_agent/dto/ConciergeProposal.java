package com.example.travel_crisis_agent.dto;

import lombok.Data;

@Data
public class ConciergeProposal {
    String recommendedFlightNumber;
    int finalCostInr;
    String userAlertMessage;
    String draftedHotelEmail;
}
