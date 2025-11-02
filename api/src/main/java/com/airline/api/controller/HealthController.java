package com.airline.api.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/")
    public Map<String, Object> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Airline API is running");
        response.put("timestamp", LocalDateTime.now());
        response.put("version", "1.0.0");
        response.put("endpoints", Map.of(
            "health", Map.of(
                "url", "/health",
                "method", "GET",
                "description", "Health check endpoint"
            ),
            "login", Map.of(
                "url", "/api/auth/login",
                "method", "POST",
                "description", "Authenticate and get JWT token",
                "body", Map.of("empId", "string", "password", "string")
            ),
            "flights", Map.of(
                "url", "/api/flights",
                "method", "GET",
                "description", "Get all flights (requires JWT token)",
                "authentication", "Bearer <token>"
            )
        ));
        response.put("howToTest", Map.of(
            "curl", "curl -X POST http://localhost:9090/api/auth/login -H \"Content-Type: application/json\" -d \"{\\\"empId\\\":\\\"your-id\\\",\\\"password\\\":\\\"your-password\\\"}\"",
            "browser", "Use browser extensions like 'REST Client' or tools like Postman to send POST requests"
        ));
        return response;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now().toString());
        return response;
    }
}
