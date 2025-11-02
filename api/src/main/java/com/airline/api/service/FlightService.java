package com.airline.api.service;

import com.airline.api.dto.FlightDto;
import com.airline.api.entity.Flight;
import com.airline.api.repository.FlightRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final FlightMapper flightMapper;

    public FlightService(FlightRepository flightRepository, FlightMapper flightMapper) {
        this.flightRepository = flightRepository;
        this.flightMapper = flightMapper;
    }

    public Page<FlightDto> searchFlights(String flightNumber, LocalDate date,
            String departureAirport, String arrivalAirport,
            Pageable pageable) {
        @SuppressWarnings("null")
        Specification<Flight> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Add predicate for flight number if provided
            if (flightNumber != null && !flightNumber.isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.upper(root.get("flightNumber")),
                        flightNumber.toUpperCase()));
            }

            // Add predicate for flight date if provided
            if (date != null) {
                predicates.add(criteriaBuilder.equal(root.get("flightDate"), date));
            }

            // Add predicate for departure airport if provided
            if (departureAirport != null && !departureAirport.isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.upper(root.get("departureAirport").get("airportId")),
                        departureAirport.toUpperCase()));
            }

            // Add predicate for arrival airport if provided
            if (arrivalAirport != null && !arrivalAirport.isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.upper(root.get("arrivalAirport").get("airportId")),
                        arrivalAirport.toUpperCase()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        @SuppressWarnings("null")
        Page<Flight> flightPage = flightRepository.findAll(spec, pageable);

        return flightPage.map(flightMapper::toDto);
    }
}