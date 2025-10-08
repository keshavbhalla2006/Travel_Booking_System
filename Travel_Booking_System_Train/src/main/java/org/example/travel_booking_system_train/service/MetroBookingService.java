package org.example.travel_booking_system_train.service;

import org.example.travel_booking_system_train.model.MetroBooking;
import org.example.travel_booking_system_train.model.Station;
import org.example.travel_booking_system_train.repository.MetroBookingRepository;
import org.example.travel_booking_system_train.repository.StationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MetroBookingService {

    private final MetroBookingRepository bookingRepository;
    private final StationRepository stationRepository;

    public MetroBookingService(MetroBookingRepository bookingRepository, StationRepository stationRepository) {
        this.bookingRepository = bookingRepository;
        this.stationRepository = stationRepository;
    }

    public MetroBooking createBooking(String username, Long fromStationId, Long toStationId) {
        Station fromStation = stationRepository.findById(fromStationId)
                .orElseThrow(() -> new RuntimeException("From station not found"));
        Station toStation = stationRepository.findById(toStationId)
                .orElseThrow(() -> new RuntimeException("To station not found"));

        MetroBooking booking = new MetroBooking();
        booking.setUsername(username);
        booking.setFromStation(fromStation);
        booking.setToStation(toStation);
        booking.setCreatedAt(LocalDateTime.now()); // ✅ add timestamp

        return bookingRepository.save(booking);
    }
    public boolean deleteBooking(Long id, String username) {
        return bookingRepository.findById(id).map(booking -> {
            if (!booking.getUsername().equals(username)) {
                throw new RuntimeException("Unauthorized cancel attempt");
            }
            bookingRepository.deleteById(id);
            return true;
        }).orElse(false);
    }






    public List<MetroBooking> getBookingsByUsername(String username) {
        return bookingRepository.findByUsername(username);
    }
}
