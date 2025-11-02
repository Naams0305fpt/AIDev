package com.airline.api.service;

import com.airline.api.dto.DepartmentDto;
import com.airline.api.dto.LoginRequest;
import com.airline.api.dto.LoginResponse;
import com.airline.api.dto.UserDto;
import com.airline.api.entity.Dept;
import com.airline.api.entity.Emplo;
import com.airline.api.repository.EmploRepository;
import com.airline.api.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private EmploRepository emploRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private LoginRequest loginRequest;
    private Emplo sampleEmplo;
    private Dept sampleDept;
    private String sampleToken;

    @BeforeEach
    void setUp() {
        // Setup sample department
        sampleDept = new Dept(1, "Flight Operations");

        // Setup sample employee
        sampleEmplo = new Emplo(
                "EMP001",
                "John",
                "Doe",
                "john.doe@airline.com",
                "$2a$10$hashedpassword",
                sampleDept);

        // Setup login request
        loginRequest = new LoginRequest("EMP001", "password123");

        // Setup sample JWT token
        sampleToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJFTVAwMDEifQ.token";
    }

    @Test
    void whenLoginSucceeds_ShouldReturnLoginResponse() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(emploRepository.findByEmpId("EMP001"))
                .thenReturn(Optional.of(sampleEmplo));
        when(jwtService.generateToken(sampleEmplo))
                .thenReturn(sampleToken);

        // Act
        LoginResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response, "LoginResponse should not be null");
        assertEquals(sampleToken, response.token(), "Token should match the generated token");
        assertEquals("Bearer", response.tokenType(), "Token type should be 'Bearer'");

        // Verify user details
        UserDto userDto = response.user();
        assertNotNull(userDto, "UserDto should not be null");
        assertEquals("EMP001", userDto.empId(), "Employee ID should match");
        assertEquals("John", userDto.firstname(), "First name should match");
        assertEquals("john.doe@airline.com", userDto.email(), "Email should match");

        // Verify department details
        DepartmentDto deptDto = userDto.department();
        assertNotNull(deptDto, "DepartmentDto should not be null");
        assertEquals(1, deptDto.deptId(), "Department ID should match");
        assertEquals("Flight Operations", deptDto.name(), "Department name should match");

        // Verify method calls
        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(emploRepository, times(1)).findByEmpId("EMP001");
        verify(jwtService, times(1)).generateToken(sampleEmplo);
    }

    @Test
    void whenLoginFails_ShouldThrowException() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> {
            authService.login(loginRequest);
        }, "Should throw BadCredentialsException when authentication fails");

        // Verify that repository and JWT service are never called
        verify(emploRepository, never()).findByEmpId(anyString());
        verify(jwtService, never()).generateToken(any(Emplo.class));
    }

    @Test
    void whenEmployeeNotFound_ShouldThrowException() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(emploRepository.findByEmpId("EMP001"))
                .thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        }, "Should throw RuntimeException when employee not found");

        assertEquals("Employee not found", exception.getMessage());

        // Verify JWT service is never called
        verify(jwtService, never()).generateToken(any(Emplo.class));
    }

    @Test
    void whenLoginWithNullCredentials_ShouldThrowException() {
        // Arrange
        LoginRequest nullRequest = new LoginRequest(null, null);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> {
            authService.login(nullRequest);
        }, "Should throw BadCredentialsException for null credentials");
    }

    @Test
    void whenLoginWithDifferentEmployee_ShouldReturnCorrectResponse() {
        // Arrange
        Dept engineeringDept = new Dept(2, "Engineering");
        Emplo engineerEmplo = new Emplo(
                "EMP002",
                "Jane",
                "Smith",
                "jane.smith@airline.com",
                "$2a$10$anotherhashedpassword",
                engineeringDept);
        LoginRequest engineerLogin = new LoginRequest("EMP002", "password456");
        String engineerToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJFTVAwMDIifQ.token";

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(emploRepository.findByEmpId("EMP002"))
                .thenReturn(Optional.of(engineerEmplo));
        when(jwtService.generateToken(engineerEmplo))
                .thenReturn(engineerToken);

        // Act
        LoginResponse response = authService.login(engineerLogin);

        // Assert
        assertNotNull(response);
        assertEquals(engineerToken, response.token());
        assertEquals("EMP002", response.user().empId());
        assertEquals("Jane", response.user().firstname());
        assertEquals("jane.smith@airline.com", response.user().email());
        assertEquals(2, response.user().department().deptId());
        assertEquals("Engineering", response.user().department().name());
    }
}
