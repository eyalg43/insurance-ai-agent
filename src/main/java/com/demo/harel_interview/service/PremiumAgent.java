package com.demo.harel_interview.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

/**
 * SubAgent: Specialized agent for complex premium calculations.
 *
 * The main agent delegates to this subagent when the calculation
 * is too complex — it needs AI reasoning with property value.
 *
 * This is the Orchestration pattern: main agent → delegates → subagent → returns result
 */
@Service
public class PremiumAgent {

    @Value("${openai.api.key}")
    private String apiKey;

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private final RestTemplate restTemplate = new RestTemplate();

    // Specialized subagent: handles detailed premium breakdown with property value
    public String calculateDetailedPremium(int age, String plan, int propertyValue) {
        try {
            String prompt = String.format(
                    "Calculate a detailed insurance premium for: age=%d, plan=%s, property value=%d NIS. " +
                    "Break down: base rate, age factor, property value factor, and total monthly premium. Be specific with numbers.",
                    age, plan, propertyValue
            );

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-4o-mini");
            requestBody.put("messages", List.of(
                Map.of("role", "system", "content", "You are a specialized insurance premium calculator. Always give exact numbers in NIS."),
                Map.of("role", "user", "content", prompt)
            ));

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(OPENAI_URL, entity, Map.class);

            List<Map> choices = (List<Map>) response.getBody().get("choices");
            Map message = (Map) choices.get(0).get("message");
            return (String) message.get("content");

        } catch (Exception e) {
            return "Premium calculation error: " + e.getMessage();
        }
    }
}
