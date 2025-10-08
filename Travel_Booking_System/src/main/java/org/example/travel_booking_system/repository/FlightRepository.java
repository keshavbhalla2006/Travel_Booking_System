package org.example.travel_booking_system.repository;

import org.example.travel_booking_system.model.Flight;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlightRepository extends JpaRepository<Flight, Long> { }
