package com.airline.api.service;

import com.airline.api.dto.DepartmentDto;
import com.airline.api.dto.LoginRequest;
import com.airline.api.dto.LoginResponse;
import com.airline.api.dto.UserDto;
import com.airline.api.entity.Emplo;
import com.airline.api.repository.EmploRepository;
import com.airline.api.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmploRepository emploRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager,
            EmploRepository emploRepository,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.emploRepository = emploRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest loginRequest) {
        // Authenticate the user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.empId(),
                        loginRequest.password()));

        // Fetch employee details
        Emplo emplo = emploRepository.findByEmpId(loginRequest.empId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Generate JWT token
        String token = jwtService.generateToken(emplo);

        // Create DTOs
        DepartmentDto departmentDto = new DepartmentDto(
                emplo.getDepartment().getDeptId(),
                emplo.getDepartment().getName());

        UserDto userDto = new UserDto(
                emplo.getEmpId(),
                emplo.getFirstname(),
                emplo.getEmail(),
                departmentDto);

        // Return login response
        return new LoginResponse(token, "Bearer", userDto);
    }
}