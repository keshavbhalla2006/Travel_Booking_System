package org.example.travel_booking_system.repository;

import org.example.travel_booking_system.model.FlightBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlightBookingRepository extends JpaRepository<FlightBooking, Long> {
    List<FlightBooking> findByUsername(String username);
    FlightBooking findByRazorpayOrderId(String orderId);
}
