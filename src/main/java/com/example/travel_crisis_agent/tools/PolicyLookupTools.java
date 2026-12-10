package com.example.travel_crisis_agent.tools;

import com.example.travel_crisis_agent.repo.AirlinePolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@RequiredArgsConstructor
@Component
public class PolicyLookupTools {
    private final AirlinePolicyRepository policyRepository;

    @Tool(description = "Checks airline fare rules and delay entitlements from PostgreSQL for a given airline and ticket type")
    public Map<String, Object> checkFareRules(
            @ToolParam(description = "Airline name, e.g. Air India") String airlineName,
            @ToolParam(description = "Ticket class, e.g. Flexi-Economy") String ticketType,
            @ToolParam(description = "Delay duration in minutes") int delayMinutes) {

        System.out.println("[TOOL: PolicyLookup] Querying DB for airline=" + airlineName + ", ticket=" + ticketType);

        return policyRepository.findFirstByAirlineNameIgnoreCaseAndTicketTypeIgnoreCase(airlineName, ticketType)
                .map(policy -> {
                    boolean eligible = delayMinutes >= policy.getMinDelayMinutes() && policy.isFreeRebooking();
                    return Map.<String, Object>of(
                            "freeRebookingEligible", eligible,
                            "allowedAirline", eligible ? policy.getAirlineName() : "None",
                            "mealVoucherInr", eligible ? policy.getMealVoucherAmountInr() : 0,
                            "summary", policy.getPolicyDescription()
                    );
                })
                .orElse(Map.of(
                        "freeRebookingEligible", false,
                        "allowedAirline", "None",
                        "mealVoucherInr", 0,
                        "summary", "No special policy found; standard change fees apply."
                ));
    }
}