package com.example.ems.ai;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/ask")
    public ResponseEntity<Map<String, String>> askAI(@RequestParam(required = false) String question) {
        String answer = aiService.askAI(question);
        return ResponseEntity.ok(Map.of("response", answer));
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, String>> askAIPost(
            @RequestParam(required = false) String question,
            @RequestBody(required = false) Map<String, String> body) {

        String query = question;
        if ((query == null || query.isBlank()) && body != null) {
            query = body.get("question");
        }

        String answer = aiService.askAI(query);
        return ResponseEntity.ok(Map.of("response", answer));
    }
}
