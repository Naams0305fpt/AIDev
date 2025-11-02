package com.airline.api.security;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.airline.api.entity.Emplo;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration:86400000}") // Default 24 hours
    private long expiration;
    
    public String generateToken(Emplo emplo) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("empId", emplo.getEmpId());
        claims.put("email", emplo.getEmail());
        claims.put("firstname", emplo.getFirstname());
        claims.put("deptId", emplo.getDepartment().getDeptId());
        
        return Jwts.builder()
                .claims(claims)
                .subject(emplo.getEmpId())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }
    
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
}