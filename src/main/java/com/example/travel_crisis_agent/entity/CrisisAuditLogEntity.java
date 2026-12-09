package com.example.travel_crisis_agent.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name="crisis_audit_logs")
@Builder
public class CrisisAuditLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tripId;

    private int detectedDelayMinutes;

    @Column(columnDefinition = "TEXT")
    private String flightFinderOutputJson;

    @Column(columnDefinition = "TEXT")
    private String policyAgentOutputJson;

    @Column(columnDefinition = "TEXT")
    private String conciergeProposalJson;

    private boolean userApproved;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;
}
