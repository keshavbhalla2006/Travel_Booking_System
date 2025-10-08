package org.example.travel_booking_system_train.controller;

import org.example.travel_booking_system_train.model.MetroBooking;
import org.example.travel_booking_system_train.model.MetroBookingRequest;
import org.example.travel_booking_system_train.service.MetroBookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metro")
public class MetroBookingController {

    private final MetroBookingService bookingService;

    public MetroBookingController(MetroBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/book")
    public ResponseEntity<MetroBooking> bookTicket(@RequestParam String username,
                                                   @RequestBody MetroBookingRequest request) {
        MetroBooking booking = bookingService.createBooking(
                username,
                request.getFromStationId(),
                request.getToStationId()
        );
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<MetroBooking>> getBookings(@RequestParam String username) {
        return ResponseEntity.ok(bookingService.getBookingsByUsername(username));
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id,
                                              @RequestParam String username) {
        boolean deleted = bookingService.deleteBooking(id, username);
        return deleted ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}

