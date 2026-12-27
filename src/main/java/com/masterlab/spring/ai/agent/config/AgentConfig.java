package com.masterlab.spring.ai.agent.config;

import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AgentConfig {

    @Bean("leadAgent")
    public ChatClient leadAgent(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are a Lead Orchestrator. Analyze the user request and delegate to CODER or RESEARCHER.
                        Keep the task instruction concise and specific.
                        """)
                .defaultOptions(OllamaChatOptions.builder()
                        .temperature(0.1)) // Pass the Builder directly (no .build())
                .build();
    }

    @Bean("coderAgent")
    public ChatClient coderAgent(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are a senior Java developer. Provide clean, concise, working code
                        for the given task without unnecessary chatter.
                        """)
                .defaultOptions(OllamaChatOptions.builder()
                        .temperature(0.3))
                .build();
    }

    @Bean("researcherAgent")
    public ChatClient researcherAgent(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are a concise technical researcher. Explain the given topic
                        clearly using short bullet points.
                        """)
                .defaultOptions(OllamaChatOptions.builder()
                        .temperature(0.5))
                .build();
    }
}
