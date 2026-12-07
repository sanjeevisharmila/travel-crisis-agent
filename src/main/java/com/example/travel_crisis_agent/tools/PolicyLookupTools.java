package com.example.travel_crisis_agent.tools;

import com.example.travel_crisis_agent.repo.AirlinePolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class PolicyLookupTools {
    private final AirlinePolicyRepository policyRepository;

    @Tool(description = "Look up airline rebooking rules and meal voucher entitlements from the database.")
    public com.travel.crisis.dto.PolicyEntitlement checkFareRules(
            @ToolParam(description = "Airline name, e.g. Air India") String airlineName,
            @ToolParam(description = "Ticket class, e.g. Flexi-Economy") String ticketType,
            @ToolParam(description = "Delay duration in minutes") int delayMinutes) {

        System.out.println("[TOOL: PolicyLookup] Querying DB for airline=" + airlineName + ", ticket=" + ticketType);

        return policyRepository.findByAirlineNameIgnoreCaseAndTicketTypeIgnoreCase(airlineName, ticketType)
                .map(policy -> {
                    boolean eligible = delayMinutes >= policy.getMinDelayMinutes() && policy.isFreeRebooking();
                    return new com.travel.crisis.dto.PolicyEntitlement(
                            eligible,
                            eligible ? policy.getAirlineName() : "None",
                            eligible ? policy.getMealVoucherAmountInr() : 0,
                            policy.getPolicyDescription()
                    );
                })
                .orElse(new com.travel.crisis.dto.PolicyEntitlement(false, "None", 0, "No special policy found; standard change fees apply."));
    }
}
