package com.masterlab.spring.ai.rag.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.masterlab.spring.ai.rag.service.DocumentIngestionService;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadDocuments(
            DocumentIngestionService ingestionService) {

        return args -> ingestionService.ingest();
    }
}