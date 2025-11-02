package com.airline.api.controller;

import com.airline.api.dto.FlightDto;
import com.airline.api.dto.PaginatedFlightResponse;
import com.airline.api.service.FlightService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping("/search")
    public ResponseEntity<PaginatedFlightResponse> searchFlights(
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String departureAirport,
            @RequestParam(required = false) String arrivalAirport,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) {

        Pageable pageable = PageRequest.of(page, limit);

        Page<FlightDto> flightPage = flightService.searchFlights(
                flightNumber,
                date,
                departureAirport,
                arrivalAirport,
                pageable);

        PaginatedFlightResponse response = new PaginatedFlightResponse(
                flightPage.getContent(),
                flightPage.getNumber(),
                flightPage.getSize(),
                flightPage.getTotalElements());

        return ResponseEntity.ok(response);
    }
}