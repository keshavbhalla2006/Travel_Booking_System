package org.example.travel_booking_system.model;

import java.time.LocalDateTime;

public class MetroBooking {

    private Long id;
    private String username;

    // nested objects coming from JSON
    private Station fromStation;
    private Station toStation;

    private LocalDateTime createdAt;

    // booking status (e.g., BOOKED, CANCELLED)
    private String status;

    // --- convenience getters for Thymeleaf ---
    public String getFromStationName() {
        return fromStation != null
                ? fromStation.getName() + " (" + fromStation.getLine() + ")"
                : "Unknown";
    }

    public String getToStationName() {
        return toStation != null
                ? toStation.getName() + " (" + toStation.getLine() + ")"
                : "Unknown";
    }

    // --- getters & setters ---
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public Station getFromStation() {
        return fromStation;
    }
    public void setFromStation(Station fromStation) {
        this.fromStation = fromStation;
    }

    public Station getToStation() {
        return toStation;
    }
    public void setToStation(Station toStation) {
        this.toStation = toStation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
