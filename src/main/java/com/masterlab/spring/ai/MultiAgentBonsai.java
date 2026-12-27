package com.masterlab.spring.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MultiAgentBonsai {

    private static final String OLLAMA_CHAT_URL = "http://localhost:11434/api/chat";
    private static final String MODEL_NAME = "bonsai-2:2b";
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // 1. Define Agent System Prompts
    private static final String LEAD_SYSTEM_PROMPT =
            "You are a Lead Orchestrator. Analyze the user request and delegate to either CODER or RESEARCHER. " +
            "Respond ONLY in valid JSON with two keys: \"agent\" (must be CODER or RESEARCHER) and \"task\" (clear instruction for the sub-agent).";

    private static final String CODER_SYSTEM_PROMPT =
            "You are a senior Java developer. Provide clean, concise, working code for the given task without unnecessary chatter.";

    private static final String RESEARCHER_SYSTEM_PROMPT =
            "You are a concise technical researcher. Explain the given topic clearly using short bullet points.";

    public static void main(String[] args) throws Exception {
        // Test 1: Routing to CODER
        runMultiAgentWorkflow("Write a Java method to reverse a string without using StringBuilder.");

        System.out.println("\n==================================================\n");

        // Test 2: Routing to RESEARCHER
        runMultiAgentWorkflow("Explain why virtual threads in Java 21 improve throughput.");
    }

    public static void runMultiAgentWorkflow(String userPrompt) throws Exception {
        System.out.println("USER REQUEST: " + userPrompt);

        // Step 1: Lead Agent decides which Sub-Agent to call (enforcing JSON output)
        String leadJsonResponse = callOllama(LEAD_SYSTEM_PROMPT, userPrompt, 0.1, true);
        System.out.println("\n[Lead Agent Decision]: " + leadJsonResponse);

        // Extract "agent" and "task" from JSON
        String targetAgent = extractJsonField(leadJsonResponse, "agent").toUpperCase();
        String subTask = extractJsonField(leadJsonResponse, "task");
        if (subTask.isEmpty()) {
            subTask = userPrompt; // Fallback if 2B model omits task text
        }

        // Step 2: Execute the chosen Sub-Agent
        String subAgentResponse;
        if (targetAgent.contains("CODER")) {
            System.out.println("[Routing to Sub-Agent]: CODER -> Task: " + subTask);
            subAgentResponse = callOllama(CODER_SYSTEM_PROMPT, subTask, 0.3, false);
        } else {
            System.out.println("[Routing to Sub-Agent]: RESEARCHER -> Task: " + subTask);
            subAgentResponse = callOllama(RESEARCHER_SYSTEM_PROMPT, subTask, 0.5, false);
        }

        // Step 3: Output final result
        System.out.println("\n[Final Sub-Agent Output]:\n" + subAgentResponse);
    }

    private static String callOllama(String systemPrompt, String userMessage, double temperature, boolean jsonMode) throws Exception {
        String formatField = jsonMode ? "\"format\": \"json\"," : "";

        String payload = "{" +
                "\"model\": \"" + MODEL_NAME + "\"," +
                formatField +
                "\"stream\": false," +
                "\"options\": {\"temperature\": " + temperature + "}," +
                "\"messages\": [" +
                    "{\"role\": \"system\", \"content\": " + escapeJson(systemPrompt) + "}," +
                    "{\"role\": \"user\", \"content\": " + escapeJson(userMessage) + "}" +
                "]" +
                "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OLLAMA_CHAT_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Ollama API Error (" + response.statusCode() + "): " + response.body());
        }

        // Extract the assistant's "content" field from Ollama's JSON response
        return extractAssistantContent(response.body());
    }

    // Helper: Safely escape strings for JSON payloads
    private static String escapeJson(String text) {
        return "\"" + text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r") + "\"";
    }

    // Helper: Lightweight extractor for flat JSON keys (e.g., "agent" or "task")
    private static String extractJsonField(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return unescapeJson(matcher.group(1));
        }
        return "";
    }

    // Helper: Extracts "message":{"role":"assistant","content":"..."} from Ollama's response
    private static String extractAssistantContent(String responseBody) {
        Pattern pattern = Pattern.compile("\"content\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
        Matcher matcher = pattern.matcher(responseBody);
        if (matcher.find()) {
            return unescapeJson(matcher.group(1));
        }
        return responseBody;
    }

    private static String unescapeJson(String text) {
        return text.replace("\\n", "\n")
                   .replace("\\r", "\r")
                   .replace("\\\"", "\"")
                   .replace("\\\\", "\\");
    }
    
}
