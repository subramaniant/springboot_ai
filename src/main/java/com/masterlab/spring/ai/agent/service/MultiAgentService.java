package com.masterlab.spring.ai.agent.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class MultiAgentService {

    private final ChatClient leadAgent;
    private final ChatClient coderAgent;
    private final ChatClient researcherAgent;

    public MultiAgentService(
            @Qualifier("leadAgent") ChatClient leadAgent,
            @Qualifier("coderAgent") ChatClient coderAgent,
            @Qualifier("researcherAgent") ChatClient researcherAgent) {
        this.leadAgent = leadAgent;
        this.coderAgent = coderAgent;
        this.researcherAgent = researcherAgent;
    }

    // Structured JSON contract for the Lead Agent
    public record RoutingDecision(String agent, String task) {}

    public String execute(String userPrompt) {
        // Step 1: Lead Agent routes the request into a typed Java record
        RoutingDecision decision = leadAgent.prompt()
                .user(userPrompt)
                .call()
                .entity(RoutingDecision.class);

        if (decision == null || decision.agent() == null) {
            return researcherAgent.prompt().user(userPrompt).call().content();
        }

        String task = (decision.task() == null || decision.task().isBlank())
                ? userPrompt
                : decision.task();

        // Step 2: Route to the selected Sub-Agent
        if (decision.agent().toUpperCase().contains("CODER")) {
            return coderAgent.prompt()
                    .user(task)
                    .call()
                    .content();
        } else {
            return researcherAgent.prompt()
                    .user(task)
                    .call()
                    .content();
        }
    }
}
