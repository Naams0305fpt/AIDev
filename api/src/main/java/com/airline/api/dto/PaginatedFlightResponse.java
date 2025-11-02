package com.airline.api.dto;

import java.util.List;

public record PaginatedFlightResponse(
        List<FlightDto> flights,
        int page,
        int limit,
        long totalResults) {
}