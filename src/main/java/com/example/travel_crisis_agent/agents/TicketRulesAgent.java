package com.example.travel_crisis_agent.agents;

import com.example.travel_crisis_agent.dto.PolicyEntitlement;
import com.example.travel_crisis_agent.tools.PolicyLookupTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class TicketRulesAgent {
    private final ChatClient chatClient;

    public TicketRulesAgent(ChatClient.Builder builder, PolicyLookupTools policyLookupTools) {
        this.chatClient = builder
                .defaultSystem("""
                You are an Airline Fare & Policy Auditor Agent.
                Your ONLY job is to check the passenger's ticket rules using the checkFareRules tool.
                Never guess rules—always rely strictly on the tool output.
                """)
                .defaultTools(policyLookupTools)
                .build();
    }

    public PolicyEntitlement evaluateRules(String airlineName, String ticketType, int delayMinutes) {
        return chatClient.prompt()
                .user("Check entitlements for airline '" + airlineName + "', ticket '" + ticketType +
                        "' with a " + delayMinutes + " minute delay.")
                .call()
                .entity(PolicyEntitlement.class);
    }
}
