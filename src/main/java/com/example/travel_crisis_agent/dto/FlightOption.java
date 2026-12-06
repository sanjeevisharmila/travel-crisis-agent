package com.example.travel_crisis_agent.dto;

import lombok.Data;

@Data
public class FlightOption {
    String flightNumber;
    String airline;
    String departureTime;
    int priceInInr;
    int seatsAvailabl;
}
