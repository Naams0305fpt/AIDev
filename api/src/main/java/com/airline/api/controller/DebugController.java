package com.airline.api.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.airline.api.entity.Emplo;
import com.airline.api.repository.EmploRepository;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    private final EmploRepository emploRepository;
    private final PasswordEncoder passwordEncoder;

    public DebugController(EmploRepository emploRepository, PasswordEncoder passwordEncoder) {
        this.emploRepository = emploRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/check-user")
    public Map<String, Object> checkUser(@RequestParam String empId) {
        Map<String, Object> response = new HashMap<>();
        Optional<Emplo> emploOpt = emploRepository.findByEmpId(empId);
        
        if (emploOpt.isPresent()) {
            Emplo emplo = emploOpt.get();
            response.put("found", true);
            response.put("empId", emplo.getEmpId());
            response.put("email", emplo.getEmail());
            response.put("passwordHash", emplo.getPasswordHash());
            response.put("hashStartsWith", emplo.getPasswordHash().substring(0, Math.min(10, emplo.getPasswordHash().length())));
        } else {
            response.put("found", false);
        }
        
        return response;
    }

    @GetMapping("/hash-password")
    public Map<String, String> hashPassword(@RequestParam String password) {
        String hashed = passwordEncoder.encode(password);
        return Map.of("password", password, "hashed", hashed);
    }

    @GetMapping("/verify-password")
    public Map<String, Object> verifyPassword(
            @RequestParam String empId, 
            @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        Optional<Emplo> emploOpt = emploRepository.findByEmpId(empId);
        
        if (emploOpt.isPresent()) {
            Emplo emplo = emploOpt.get();
            boolean matches = passwordEncoder.matches(password, emplo.getPasswordHash());
            response.put("found", true);
            response.put("passwordMatches", matches);
            response.put("storedHash", emplo.getPasswordHash());
        } else {
            response.put("found", false);
        }
        
        return response;
    }
}
