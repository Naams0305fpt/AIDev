package com.airline.api.dto;

public record UserDto(String empId, String firstname, String email, DepartmentDto department) {
}