package com.demo.harel_interview.controller;

import com.demo.harel_interview.service.AgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    // POST /agent/chat
    // Body: { "sessionId": "user123", "question": "Am I covered for water damage?" }
    // Returns: { "answer": "...", "sessionId": "user123" }
    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        String sessionId = request.get("sessionId");

        if (question == null || question.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Question is required"));
        }
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "sessionId is required"));
        }

        String answer = agentService.chat(sessionId, question);
        return ResponseEntity.ok(Map.of("answer", answer, "sessionId", sessionId));
    }

    // DELETE /agent/session/{sessionId}
    // Clears conversation memory for this session
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, String>> clearSession(@PathVariable String sessionId) {
        agentService.clearSession(sessionId);
        return ResponseEntity.ok(Map.of("message", "Session cleared"));
    }
}
