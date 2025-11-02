package com.airline.api.dto;

public record LoginResponse(String token, String tokenType, UserDto user) {
}