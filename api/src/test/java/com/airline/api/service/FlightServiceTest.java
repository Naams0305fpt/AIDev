package com.airline.api.service;

import com.airline.api.dto.AirplaneDto;
import com.airline.api.dto.AirportDto;
import com.airline.api.dto.FlightDto;
import com.airline.api.entity.Airplane;
import com.airline.api.entity.Airport;
import com.airline.api.entity.Flight;
import com.airline.api.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({ "null", "unchecked" })
class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private FlightMapper flightMapper;

    @InjectMocks
    private FlightService flightService;

    private Airport jfkAirport;
    private Airport laxAirport;
    private Airplane boeing737;
    private Flight sampleFlight1;
    private Flight sampleFlight2;
    private FlightDto sampleFlightDto1;
    private FlightDto sampleFlightDto2;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        // Setup airports
        jfkAirport = new Airport("JFK", "John F. Kennedy International Airport", "New York", "USA");
        laxAirport = new Airport("LAX", "Los Angeles International Airport", "Los Angeles", "USA");

        // Setup airplane
        boeing737 = new Airplane("B737-800", "Boeing 737-800", 189);

        // Setup flights
        sampleFlight1 = new Flight(
                1,
                "CB1104",
                LocalDate.of(2025, 6, 15),
                LocalTime.of(8, 0),
                LocalTime.of(11, 30),
                jfkAirport,
                laxAirport,
                150,
                boeing737);

        sampleFlight2 = new Flight(
                2,
                "CB1105",
                LocalDate.of(2025, 6, 15),
                LocalTime.of(14, 0),
                LocalTime.of(17, 30),
                jfkAirport,
                laxAirport,
                120,
                boeing737);

        // Setup flight DTOs
        AirportDto jfkDto = new AirportDto("JFK", "John F. Kennedy International Airport", "New York");
        AirportDto laxDto = new AirportDto("LAX", "Los Angeles International Airport", "Los Angeles");
        AirplaneDto airplaneDto = new AirplaneDto("B737-800", "Boeing 737-800", 189);

        sampleFlightDto1 = new FlightDto(
                1,
                "CB1104",
                LocalDate.of(2025, 6, 15),
                LocalTime.of(8, 0),
                LocalTime.of(11, 30),
                jfkDto,
                laxDto,
                150,
                airplaneDto);

        sampleFlightDto2 = new FlightDto(
                2,
                "CB1105",
                LocalDate.of(2025, 6, 15),
                LocalTime.of(14, 0),
                LocalTime.of(17, 30),
                jfkDto,
                laxDto,
                120,
                airplaneDto);

        pageable = PageRequest.of(0, 10);
    }

    @Test
    void whenSearchFlights_ShouldReturnPaginatedDto() {
        // Arrange
        List<Flight> flights = Arrays.asList(sampleFlight1, sampleFlight2);
        Page<Flight> flightPage = new PageImpl<>(flights, pageable, flights.size());

        when(flightRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(flightPage);
        when(flightMapper.toDto(sampleFlight1)).thenReturn(sampleFlightDto1);
        when(flightMapper.toDto(sampleFlight2)).thenReturn(sampleFlightDto2);

        // Act
        Page<FlightDto> result = flightService.searchFlights(
                "CB1104",
                LocalDate.of(2025, 6, 15),
                "JFK",
                "LAX",
                pageable);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.getTotalElements(), "Should return 2 flights");
        assertEquals(2, result.getContent().size(), "Content size should be 2");

        // Verify first flight
        FlightDto firstFlight = result.getContent().get(0);
        assertEquals(1, firstFlight.flightId(), "Flight ID should match");
        assertEquals("CB1104", firstFlight.flightNumber(), "Flight number should match");
        assertEquals(LocalDate.of(2025, 6, 15), firstFlight.flightDate(), "Flight date should match");
        assertEquals(150, firstFlight.availableSeats(), "Available seats should match");

        // Verify second flight
        FlightDto secondFlight = result.getContent().get(1);
        assertEquals(2, secondFlight.flightId(), "Flight ID should match");
        assertEquals("CB1105", secondFlight.flightNumber(), "Flight number should match");

        // Verify method calls
        verify(flightRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        verify(flightMapper, times(2)).toDto(any(Flight.class));
    }

    @Test
    void whenSearchFlights_ShouldReturnEmptyPage() {
        // Arrange
        Page<Flight> emptyPage = Page.empty(pageable);

        when(flightRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(emptyPage);

        // Act
        Page<FlightDto> result = flightService.searchFlights(
                "INVALID",
                LocalDate.of(2025, 6, 15),
                "JFK",
                "LAX",
                pageable);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty");
        assertEquals(0, result.getTotalElements(), "Total elements should be 0");
        assertEquals(0, result.getContent().size(), "Content size should be 0");

        // Verify mapper is never called
        verify(flightMapper, never()).toDto(any(Flight.class));
    }

    @Test
    void whenSearchFlightsWithNullParameters_ShouldReturnAllFlights() {
        // Arrange
        List<Flight> flights = Arrays.asList(sampleFlight1, sampleFlight2);
        Page<Flight> flightPage = new PageImpl<>(flights, pageable, flights.size());

        when(flightRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(flightPage);
        when(flightMapper.toDto(sampleFlight1)).thenReturn(sampleFlightDto1);
        when(flightMapper.toDto(sampleFlight2)).thenReturn(sampleFlightDto2);

        // Act - search with all null parameters
        Page<FlightDto> result = flightService.searchFlights(
                null,
                null,
                null,
                null,
                pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        verify(flightRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void whenSearchFlightsWithOnlyFlightNumber_ShouldReturnFilteredResults() {
        // Arrange
        List<Flight> flights = Collections.singletonList(sampleFlight1);
        Page<Flight> flightPage = new PageImpl<>(flights, pageable, flights.size());

        when(flightRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(flightPage);
        when(flightMapper.toDto(sampleFlight1)).thenReturn(sampleFlightDto1);

        // Act
        Page<FlightDto> result = flightService.searchFlights(
                "CB1104",
                null,
                null,
                null,
                pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("CB1104", result.getContent().get(0).flightNumber());
        verify(flightMapper, times(1)).toDto(sampleFlight1);
    }

    @Test
    void whenSearchFlightsWithOnlyDate_ShouldReturnFilteredResults() {
        // Arrange
        List<Flight> flights = Arrays.asList(sampleFlight1, sampleFlight2);
        Page<Flight> flightPage = new PageImpl<>(flights, pageable, flights.size());

        when(flightRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(flightPage);
        when(flightMapper.toDto(sampleFlight1)).thenReturn(sampleFlightDto1);
        when(flightMapper.toDto(sampleFlight2)).thenReturn(sampleFlightDto2);

        // Act
        Page<FlightDto> result = flightService.searchFlights(
                null,
                LocalDate.of(2025, 6, 15),
                null,
                null,
                pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream()
                .allMatch(f -> f.flightDate().equals(LocalDate.of(2025, 6, 15))));
    }

    @Test
    void whenSearchFlightsWithAirportCodes_ShouldReturnFilteredResults() {
        // Arrange
        List<Flight> flights = Arrays.asList(sampleFlight1, sampleFlight2);
        Page<Flight> flightPage = new PageImpl<>(flights, pageable, flights.size());

        when(flightRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(flightPage);
        when(flightMapper.toDto(sampleFlight1)).thenReturn(sampleFlightDto1);
        when(flightMapper.toDto(sampleFlight2)).thenReturn(sampleFlightDto2);

        // Act
        Page<FlightDto> result = flightService.searchFlights(
                null,
                null,
                "JFK",
                "LAX",
                pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream()
                .allMatch(f -> f.departureAirport().airportId().equals("JFK") &&
                        f.arrivalAirport().airportId().equals("LAX")));
    }

    @Test
    void whenSearchFlightsWithPagination_ShouldReturnCorrectPage() {
        // Arrange
        Pageable secondPage = PageRequest.of(1, 1);
        List<Flight> flights = Collections.singletonList(sampleFlight2);
        Page<Flight> flightPage = new PageImpl<>(flights, secondPage, 2);

        when(flightRepository.findAll(any(Specification.class), eq(secondPage)))
                .thenReturn(flightPage);
        when(flightMapper.toDto(sampleFlight2)).thenReturn(sampleFlightDto2);

        // Act
        Page<FlightDto> result = flightService.searchFlights(
                null,
                LocalDate.of(2025, 6, 15),
                "JFK",
                "LAX",
                secondPage);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getNumber());
        assertEquals("CB1105", result.getContent().get(0).flightNumber());
    }

    @Test
    void whenSearchFlightsWithEmptyStrings_ShouldTreatAsNull() {
        // Arrange
        List<Flight> flights = Arrays.asList(sampleFlight1, sampleFlight2);
        Page<Flight> flightPage = new PageImpl<>(flights, pageable, flights.size());

        when(flightRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(flightPage);
        when(flightMapper.toDto(sampleFlight1)).thenReturn(sampleFlightDto1);
        when(flightMapper.toDto(sampleFlight2)).thenReturn(sampleFlightDto2);

        // Act
        Page<FlightDto> result = flightService.searchFlights(
                "",
                null,
                "",
                "",
                pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
    }
}
