package com.example.travel_crisis_agent.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "airline_policies")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AirlinePolicyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String airlineName;
    private String ticketType;
    private int minDelayMinutes;
    private boolean freeRebooking;
    private int mealVoucherAmountInr;

    @Column(columnDefinition = "TEXT")
    private String policyDescription;
}
