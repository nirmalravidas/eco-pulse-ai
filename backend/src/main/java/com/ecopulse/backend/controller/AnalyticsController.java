package com.ecopulse.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private com.ecopulse.backend.service.AiClientService aiClientService;

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@RequestBody Map<String, Object> payload, Authentication auth) {
        String text = payload.getOrDefault("text", "").toString();
        if (text.isBlank()) return ResponseEntity.badRequest().body(Map.of("error", "text required"));
        Map<String, Object> aiResp = aiClientService.generateSummary(text);
        return ResponseEntity.ok(Map.of("status", "ok", "ai", aiResp));
    }

    @PostMapping("/predict")
    public ResponseEntity<?> predict(@RequestBody Map<String, Object> payload, Authentication auth) {
        // For now forward to ai-service predict endpoint via aiClientService.analyzeFile if file provided
        if (payload.containsKey("text")) {
            Map<String, Object> aiResp = aiClientService.generateSummary(payload.get("text").toString());
            return ResponseEntity.ok(Map.of("status", "ok", "ai", aiResp));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "text required for predict"));
    }
}
