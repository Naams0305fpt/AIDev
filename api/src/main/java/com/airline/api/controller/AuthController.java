package com.airline.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.airline.api.dto.LoginRequest;
import com.airline.api.dto.LoginResponse;
import com.airline.api.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/login")
    public ResponseEntity<?> loginInfo() {
        return ResponseEntity.ok(java.util.Map.of(
            "message", "POST request required",
            "endpoint", "/api/auth/login",
            "method", "POST",
            "contentType", "application/json",
            "body", java.util.Map.of(
                "empId", "string",
                "password", "string"
            ),
            "example", """
                {
                    "empId": "your-employee-id",
                    "password": "your-password"
                }
                """
        ));
    }
}