package org.example.travel_booking_system.model;

public class MetroBookingRequest {
    private Long fromStationId;
    private Long toStationId;

    // Constructors
    public MetroBookingRequest() {}

    public MetroBookingRequest(Long fromStationId, Long toStationId) {
        this.fromStationId = fromStationId;
        this.toStationId = toStationId;
    }

    // Getters and setters
    public Long getFromStationId() {
        return fromStationId;
    }

    public void setFromStationId(Long fromStationId) {
        this.fromStationId = fromStationId;
    }

    public Long getToStationId() {
        return toStationId;
    }

    public void setToStationId(Long toStationId) {
        this.toStationId = toStationId;
    }
}
