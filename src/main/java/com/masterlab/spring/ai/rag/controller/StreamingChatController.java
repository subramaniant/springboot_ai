package com.masterlab.spring.ai.rag.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/stream")
public class StreamingChatController {

    private final ChatClient chatClient;

    public StreamingChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are a concise, helpful assistant.")
                .build();
    }

    // Simple GET endpoint for quick browser or curl testing
    @GetMapping(value = "/ask", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamGet(@RequestParam String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .advisors(new SimpleLoggerAdvisor()) 
                .stream()
                .content();
    }

    // JSON-wrapped POST endpoint (preserves leading/trailing spaces in tokens)
    public record ChatRequest(String prompt) {}
    public record ChatChunk(String token) {}

    @PostMapping(value = "/askstream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ChatChunk> streamPost(@RequestBody ChatRequest request) {
        return chatClient.prompt()
                .user(request.prompt())
                .stream()
                .content()
                .map(ChatChunk::new);
    }
}
