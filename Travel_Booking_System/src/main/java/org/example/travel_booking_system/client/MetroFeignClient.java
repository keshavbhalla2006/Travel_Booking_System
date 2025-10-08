package org.example.travel_booking_system.client;

import org.example.travel_booking_system.model.MetroBooking;
import org.example.travel_booking_system.model.MetroBookingRequest;
import org.example.travel_booking_system.model.Station;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@FeignClient(name = "train-service", url = "http://localhost:8081/api")
public interface MetroFeignClient {

    @GetMapping("metro/bookings")
    List<MetroBooking> getBookings(@RequestParam("username") String username);

    @PostMapping("metro/book")
    MetroBooking bookTicket(@RequestParam("username") String username,
                            @RequestBody MetroBookingRequest request);

    @DeleteMapping("metro/bookings/{id}")
    void cancelBooking(@PathVariable("id") Long id,
                       @RequestParam("username") String username);

    @GetMapping("/stations")
    List<Station> getAllStations();
}

