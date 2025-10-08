package org.example.travel_booking_system_train.repository;

import org.example.travel_booking_system_train.model.Station;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationRepository extends JpaRepository<Station, Long> {
}
