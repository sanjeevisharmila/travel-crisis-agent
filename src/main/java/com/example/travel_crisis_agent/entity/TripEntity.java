package com.example.travel_crisis_agent.entity;

import com.example.travel_crisis_agent.dto.TravelPreference;
import jakarta.persistence.*;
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

    @Column(name = "final_destination")
    private String finalDestination;

    @Column(name = "last_mile_distance_km")
    private Integer lastMileDistanceKm;

    @Column(name = "must_arrive_by")
    private LocalDateTime mustArriveBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "travel_preference")
    private TravelPreference travelPreference = TravelPreference.FASTEST;

    public String getFinalDestination() { return finalDestination; }
    public void setFinalDestination(String finalDestination) { this.finalDestination = finalDestination; }

    public Integer getLastMileDistanceKm() { return lastMileDistanceKm; }
    public void setLastMileDistanceKm(Integer lastMileDistanceKm) { this.lastMileDistanceKm = lastMileDistanceKm; }

    public LocalDateTime getMustArriveBy() { return mustArriveBy; }
    public void setMustArriveBy(LocalDateTime mustArriveBy) { this.mustArriveBy = mustArriveBy; }

    public TravelPreference getTravelPreference() { return travelPreference; }
    public void setTravelPreference(TravelPreference travelPreference) { this.travelPreference = travelPreference; }
}
