package com.example.travel_crisis_agent.agents;

import com.example.travel_crisis_agent.dto.PolicyEntitlement;
import com.example.travel_crisis_agent.tools.PolicyLookupTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class TicketRulesAgent {
    private final ChatClient chatClient;
    private final PolicyLookupTools policyLookupTools;

    public TicketRulesAgent(ChatClient.Builder builder, PolicyLookupTools policyLookupTools) {
        this.policyLookupTools = policyLookupTools;
        this.chatClient = builder
                .defaultSystem("""
                You are an Airline Fare & Policy Auditor Agent.
                Evaluate the passenger's ticket entitlements strictly based on the provided database policy lookup result.
                Never guess rules—rely strictly on the provided policy data.
                """)
                .build();
    }

    public PolicyEntitlement evaluateRules(String airlineName, String ticketType, int delayMinutes) {
        var policyResult = policyLookupTools.checkFareRules(airlineName, ticketType, delayMinutes);

        return chatClient.prompt()
                .user("""
                Evaluate entitlements for:
                - Airline: %s
                - Ticket Type: %s
                - Delay Minutes: %d
                - Database Policy Lookup Result: %s
                """.formatted(airlineName, ticketType, delayMinutes, policyResult))
                .call()
                .entity(PolicyEntitlement.class);
    }
}