package org.example.travel_booking_system_train.repository;

import org.example.travel_booking_system_train.model.MetroBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetroBookingRepository extends JpaRepository<MetroBooking, Long> {
    List<MetroBooking> findByUsername(String username);
}
