package com.ecopulse.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AiClientService {

    private static final Logger log = LoggerFactory.getLogger(AiClientService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${ai.service.url:http://ai-service:8000}")
    private String aiServiceUrl;

    public Map<String, Object> generateSummary(String text) {
        String url = aiServiceUrl + "/ai/generate-summary";
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> req = new HttpEntity<>(Map.of("text", text), headers);
            // simple retry loop
            for (int i = 0; i < 3; i++) {
                try {
                    ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                            url,
                            HttpMethod.POST,
                            req,
                            new ParameterizedTypeReference<>() {
                            });
                    return resp.getBody();
                } catch (RestClientException ex) {
                    log.warn("ai-service call failed (attempt {}) - {}", i + 1, ex.getMessage());
                    try { Thread.sleep(500L * (i + 1)); } catch (InterruptedException ignored) {}
                }
            }
        } catch (Exception e) {
            log.error("generateSummary error", e);
        }
        return Map.of("status", "error", "message", "ai-service unavailable");
    }

    public Map<String, Object> analyzeFile(String filename, byte[] content) {
        String url = aiServiceUrl + "/ai/analyze";
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            // For simplicity, send JSON with filename and content as base64
            String b64 = java.util.Base64.getEncoder().encodeToString(content);
            HttpEntity<Map<String, Object>> req = new HttpEntity<>(Map.of("filename", filename, "content", b64), headers);
            ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    req,
                    new ParameterizedTypeReference<>() {
                    });
            return resp.getBody();
        } catch (Exception e) {
            log.warn("analyzeFile failed: {}", e.getMessage());
            return Map.of("status", "error", "message", "ai-service error");
        }
    }
}
