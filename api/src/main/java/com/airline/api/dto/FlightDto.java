package com.airline.api.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record FlightDto(
        Integer flightId,
        String flightNumber,
        LocalDate flightDate,
        LocalTime departureTime,
        LocalTime arrivalTime,
        AirportDto departureAirport,
        AirportDto arrivalAirport,
        Integer availableSeats,
        AirplaneDto airplane) {
}