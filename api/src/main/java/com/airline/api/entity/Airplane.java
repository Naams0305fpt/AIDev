package com.airline.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "airplane")
public class Airplane {

    @Id
    @Column(name = "airplane_id", columnDefinition = "CHAR(20)")
    private String airplaneId;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "num_seats", nullable = false)
    private Integer totalSeats;

    public Airplane() {
    }

    public Airplane(String airplaneId, String type, Integer totalSeats) {
        this.airplaneId = airplaneId;
        this.type = type;
        this.totalSeats = totalSeats;
    }

    public String getAirplaneId() {
        return airplaneId;
    }

    public void setAirplaneId(String airplaneId) {
        this.airplaneId = airplaneId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }
}