package com.masterlab.spring.ai.rag.controller;

import org.springframework.web.bind.annotation.*;

import com.masterlab.spring.ai.rag.model.RagResponse;
import com.masterlab.spring.ai.rag.service.RagService;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping
    public RagResponse ask(@RequestParam String question) {
        return ragService.ask(question);
    }
}