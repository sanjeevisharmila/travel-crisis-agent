package com.example.travel_crisis_agent.dto;

public record FlightOption(
        String flightNumber,
        String airline,
        String departureTime,
        int priceInInr,
        int seatsAvailable
) {}