package com.ecopulse.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() { return "http://localhost:" + port; }

    @Test
    public void registerLoginRefreshLogoutFlow() {
        String email = "testuser@example.com";
        String password = "password123";

        restTemplate.getRestTemplate().setRequestFactory(
                new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory()));

        // Register
        Map<String, Object> reg = Map.of("name", "Test User", "email", email, "password", password, "role", "USER");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map<String, Object>> regResp = restTemplate.exchange(
                baseUrl() + "/auth/register",
                HttpMethod.POST,
                new HttpEntity<>(reg, headers),
                new org.springframework.core.ParameterizedTypeReference<>() {
                });
        assertEquals(200, regResp.getStatusCodeValue());
        assertNotNull(regResp.getBody());

        // Login
        Map<String, Object> loginReq = Map.of("email", email, "password", password);
        ResponseEntity<Map<String, Object>> loginResp = restTemplate.exchange(
                baseUrl() + "/auth/login",
                HttpMethod.POST,
                new HttpEntity<>(loginReq, headers),
                new org.springframework.core.ParameterizedTypeReference<>() {
                });
        assertEquals(200, loginResp.getStatusCodeValue());
        Map<String, Object> body = loginResp.getBody();
        assertNotNull(body);
        assertNotNull(body.get("token"));
        assertNotNull(body.get("refreshToken"));
        String refresh = body.get("refreshToken").toString();

        // Refresh
        ResponseEntity<Map<String, Object>> refResp = restTemplate.exchange(
                baseUrl() + "/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("refreshToken", refresh), headers),
                new org.springframework.core.ParameterizedTypeReference<>() {
                });
        assertEquals(200, refResp.getStatusCodeValue());
        assertNotNull(refResp.getBody());
        assertNotNull(refResp.getBody().get("token"));

        // Logout
        ResponseEntity<Map<String, Object>> outResp = restTemplate.exchange(
                baseUrl() + "/auth/logout",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("refreshToken", refresh), headers),
                new org.springframework.core.ParameterizedTypeReference<>() {
                });
        assertEquals(200, outResp.getStatusCodeValue());

        // Refresh should now fail
        ResponseEntity<Map<String, Object>> refFail = restTemplate.exchange(
                baseUrl() + "/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("refreshToken", refresh), headers),
                new org.springframework.core.ParameterizedTypeReference<>() {
                });
        assertEquals(400, refFail.getStatusCodeValue());
    }
}
