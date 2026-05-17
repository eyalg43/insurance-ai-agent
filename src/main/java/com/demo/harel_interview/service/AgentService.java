package com.demo.harel_interview.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main Agent Service — the core of the agentic loop (using OpenAI API).
 *
 * Flow:
 * 1. RAG: find relevant policy documents for the question
 * 2. Call OpenAI with tools defined
 * 3. If OpenAI wants to call a tool → execute it → send result back → loop
 * 4. If OpenAI is done → return final answer
 *
 * Long memory: conversation history stored per sessionId
 * Short memory: the messages list passed to OpenAI each call
 */
@Service
public class AgentService {

    @Value("${openai.api.key}")
    private String apiKey;

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    @Autowired private PolicyTools policyTools;
    @Autowired private PolicyDocuments policyDocuments;
    @Autowired private PremiumAgent premiumAgent;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    // Long memory: persists conversation history across requests per session
    private final Map<String, List<Map<String, Object>>> sessionMemory = new ConcurrentHashMap<>();

    public String chat(String sessionId, String userQuestion) {
        try {
            // Long memory: get existing conversation or start new one
            List<Map<String, Object>> messages = sessionMemory.computeIfAbsent(sessionId, k -> {
                List<Map<String, Object>> history = new ArrayList<>();
                history.add(Map.of(
                    "role", "system",
                    "content", "You are a helpful insurance assistant for Harel Insurance. " +
                               "Use the available tools to answer customer questions accurately. " +
                               "Always be specific with numbers and coverage details."
                ));
                return history;
            });

            // RAG: find relevant policy documents before calling AI
            String relevantDocs = policyDocuments.findRelevantDocuments(userQuestion);
            String enrichedQuestion = userQuestion + "\n\nRelevant policy context:\n" + relevantDocs;

            // Add user message to conversation history (short memory)
            messages.add(Map.of("role", "user", "content", enrichedQuestion));

            // Agentic loop: keep calling OpenAI until it gives a final answer
            while (true) {
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", "gpt-4o-mini");
                requestBody.put("messages", messages);
                requestBody.put("tools", getToolDefinitions());

                HttpHeaders headers = new HttpHeaders();
                headers.set("Authorization", "Bearer " + apiKey);
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
                ResponseEntity<Map> response = restTemplate.postForEntity(OPENAI_URL, entity, Map.class);

                List<Map> choices = (List<Map>) response.getBody().get("choices");
                Map choice = choices.get(0);
                Map message = (Map) choice.get("message");
                String finishReason = (String) choice.get("finish_reason");

                // AI finished — return the answer
                if ("stop".equals(finishReason)) {
                    String answer = (String) message.get("content");
                    messages.add(Map.of("role", "assistant", "content", answer));
                    return answer;
                }

                // AI wants to call tools — execute them and loop back
                if ("tool_calls".equals(finishReason)) {
                    messages.add(message);

                    List<Map> toolCalls = (List<Map>) message.get("tool_calls");
                    for (Map toolCall : toolCalls) {
                        String toolCallId = (String) toolCall.get("id");
                        Map function = (Map) toolCall.get("function");
                        String functionName = (String) function.get("name");
                        Map<String, Object> arguments = mapper.readValue(
                            (String) function.get("arguments"), Map.class
                        );

                        String toolResult = executeTool(functionName, arguments);
                        messages.add(Map.of(
                            "role", "tool",
                            "tool_call_id", toolCallId,
                            "content", toolResult
                        ));
                    }
                }
            }

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public void clearSession(String sessionId) {
        sessionMemory.remove(sessionId);
    }

    private String executeTool(String name, Map<String, Object> args) {
        switch (name) {
            case "check_coverage":
                return policyTools.checkCoverage((String) args.get("damage_type"));
            case "calculate_premium":
                int age = ((Number) args.get("age")).intValue();
                return policyTools.calculatePremium(age, (String) args.get("plan"));
            case "get_policy_details":
                return policyTools.getPolicyDetails((String) args.get("policy_name"));
            case "calculate_detailed_premium":
                int age2 = ((Number) args.get("age")).intValue();
                int propertyValue = ((Number) args.get("property_value")).intValue();
                return premiumAgent.calculateDetailedPremium(age2, (String) args.get("plan"), propertyValue);
            default:
                return "Unknown tool: " + name;
        }
    }

    private List<Map<String, Object>> getToolDefinitions() {
        return List.of(
            Map.of(
                "type", "function",
                "function", Map.of(
                    "name", "check_coverage",
                    "description", "Check if a specific type of damage is covered by insurance",
                    "parameters", Map.of(
                        "type", "object",
                        "properties", Map.of(
                            "damage_type", Map.of("type", "string", "description", "Type of damage: water, fire, theft, earthquake, flood")
                        ),
                        "required", List.of("damage_type")
                    )
                )
            ),
            Map.of(
                "type", "function",
                "function", Map.of(
                    "name", "calculate_premium",
                    "description", "Calculate monthly insurance premium based on age and plan",
                    "parameters", Map.of(
                        "type", "object",
                        "properties", Map.of(
                            "age", Map.of("type", "integer", "description", "Age of the customer"),
                            "plan", Map.of("type", "string", "description", "Insurance plan: basic or premium")
                        ),
                        "required", List.of("age", "plan")
                    )
                )
            ),
            Map.of(
                "type", "function",
                "function", Map.of(
                    "name", "get_policy_details",
                    "description", "Get full details about a specific insurance policy",
                    "parameters", Map.of(
                        "type", "object",
                        "properties", Map.of(
                            "policy_name", Map.of("type", "string", "description", "Policy name: basic or premium")
                        ),
                        "required", List.of("policy_name")
                    )
                )
            ),
            Map.of(
                "type", "function",
                "function", Map.of(
                    "name", "calculate_detailed_premium",
                    "description", "Get a detailed premium breakdown including property value. Use for complex premium questions.",
                    "parameters", Map.of(
                        "type", "object",
                        "properties", Map.of(
                            "age", Map.of("type", "integer", "description", "Age of the customer"),
                            "plan", Map.of("type", "string", "description", "Insurance plan: basic or premium"),
                            "property_value", Map.of("type", "integer", "description", "Value of the property in NIS")
                        ),
                        "required", List.of("age", "plan", "property_value")
                    )
                )
            )
        );
    }
}
