package org.example.travel_booking_system.Controller;

import org.example.travel_booking_system.client.MetroFeignClient;
import org.example.travel_booking_system.model.MetroBooking;
import org.example.travel_booking_system.model.MetroBookingRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metro/bookings")
public class MetroBookingController {

    private final MetroFeignClient metroFeignClient;

    public MetroBookingController(MetroFeignClient metroFeignClient) {
        this.metroFeignClient = metroFeignClient;
    }

    // ✅ Get all bookings for the logged-in user
    @GetMapping
    public List<MetroBooking> getBookings(@AuthenticationPrincipal UserDetails user) {
        return metroFeignClient.getBookings(user.getUsername());
    }

    // ✅ Book a ticket for the logged-in user
    @PostMapping
    public MetroBooking bookTicket(@AuthenticationPrincipal UserDetails user,
                                   @RequestBody MetroBookingRequest request) {
        return metroFeignClient.bookTicket(user.getUsername(), request);
    }

    // ✅ Cancel a booking by id (for the logged-in user)
    @DeleteMapping("/{id}")
    public void cancelBooking(@AuthenticationPrincipal UserDetails user,
                              @PathVariable Long id) {
        metroFeignClient.cancelBooking(id, user.getUsername()); // ✅ id first, username second
    }

}
