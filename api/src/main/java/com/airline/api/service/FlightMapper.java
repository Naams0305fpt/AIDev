package com.airline.api.service;

import com.airline.api.dto.AirplaneDto;
import com.airline.api.dto.AirportDto;
import com.airline.api.dto.FlightDto;
import com.airline.api.entity.Flight;
import org.springframework.stereotype.Component;

@Component
public class FlightMapper {

    public FlightDto toDto(Flight flight) {
        if (flight == null) {
            return null;
        }

        AirportDto departureAirportDto = new AirportDto(
                flight.getDepartureAirport().getAirportId(),
                flight.getDepartureAirport().getName(),
                flight.getDepartureAirport().getCity());

        AirportDto arrivalAirportDto = new AirportDto(
                flight.getArrivalAirport().getAirportId(),
                flight.getArrivalAirport().getName(),
                flight.getArrivalAirport().getCity());

        AirplaneDto airplaneDto = new AirplaneDto(
                flight.getAirplane().getAirplaneId(),
                flight.getAirplane().getType(),
                flight.getAirplane().getTotalSeats());

        return new FlightDto(
                flight.getFlightId(),
                flight.getFlightNumber(),
                flight.getFlightDate(),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                departureAirportDto,
                arrivalAirportDto,
                flight.getAvailableSeats(),
                airplaneDto);
    }
}