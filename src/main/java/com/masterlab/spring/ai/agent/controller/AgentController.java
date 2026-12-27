package com.masterlab.spring.ai.agent.controller;

import org.springframework.web.bind.annotation.*;

import com.masterlab.spring.ai.agent.service.MultiAgentService;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final MultiAgentService multiAgentService;

    public AgentController(MultiAgentService multiAgentService) {
        this.multiAgentService = multiAgentService;
    }

    @PostMapping("/ask")
    public String ask(@RequestBody String prompt) {
        return multiAgentService.execute(prompt);
    }
}
