package com.travel.crisis.dto;

public record FlightOption(
        String flightNumber,
        String airline,
        String departureTime,
        int priceInInr,
        int seatsAvailable
) {}