package com.example.travel_crisis_agent.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "trips")
public class TripEntity {
    @Id
    @Column(name = "trip_id", length = 36)
    private String tripId;

    @Column(nullable = false)
    private String passengerName;

    @Column(nullable = false)
    private String passengerEmail;

    private String hotelEmail;
    private String airlineName;

    // Incoming Flight (e.g., BLR -> DEL)
    private String leg1Flight;
    private String leg1Origin;
    private String leg1Destination;
    private LocalDateTime leg1ScheduledArrival;

    // Connecting Flight (e.g., DEL -> LHR)
    private String leg2Flight;
    private String leg2Destination;
    private LocalDateTime leg2ScheduledDeparture;

    private String ticketType;

    @Column(nullable = false)
    private String status; // MONITORING, AWAITING_APPROVAL, RESOLVED

    private String confirmedNewFlight;
    private LocalDateTime updatedAt;
}
