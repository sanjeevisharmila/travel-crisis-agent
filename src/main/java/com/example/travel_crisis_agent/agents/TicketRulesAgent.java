package com.example.travel_crisis_agent.agents;

import com.example.travel_crisis_agent.dto.PolicyEntitlement;
import com.example.travel_crisis_agent.tools.PolicyLookupTools;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TicketRulesAgent {
    private final PolicyLookupTools policyLookupTools;

    public TicketRulesAgent(PolicyLookupTools policyLookupTools) {
        this.policyLookupTools = policyLookupTools;
    }

    public PolicyEntitlement evaluateRules(String airlineName, String ticketType, int delayMinutes) {
        Map<String, Object> result = policyLookupTools.checkFareRules(airlineName, ticketType, delayMinutes);

        return new PolicyEntitlement(
                Boolean.TRUE.equals(result.get("freeRebookingEligible")),
                String.valueOf(result.getOrDefault("allowedAirline", "None")),
                ((Number) result.getOrDefault("mealVoucherInr", 0)).intValue(),
                String.valueOf(result.getOrDefault("summary", ""))
        );
    }
}