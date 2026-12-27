package com.masterlab.spring.ai.rag.controller;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;

    public record Summary(String title, List<String> keyPoints) {}
    
    @Autowired
    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {

        return chatClient
                .prompt()
                .user(message)
                .advisors(new SimpleLoggerAdvisor()) 
                .call()
                .content();
    }
    
    @GetMapping("/chatv1")
    public Summary chatv1(@RequestParam String message) {

        return chatClient
                .prompt("Return concise summaries only.")
                .user(message)
                .advisors(new SimpleLoggerAdvisor()) 
                .call()
                .entity(Summary.class);
    }
}

