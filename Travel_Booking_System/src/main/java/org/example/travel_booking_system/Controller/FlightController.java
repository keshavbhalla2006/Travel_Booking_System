package org.example.travel_booking_system.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.travel_booking_system.service.FlightService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    /**
     * Search for flights using Amadeus API
     *
     * Example: GET /flights/search?origin=DEL&destination=ATQ&date=2025-10-01&adults=1
     */
    @GetMapping("/search")
    public JsonNode searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam String date,
            @RequestParam(defaultValue = "1") int adults
    ) throws Exception {
        return flightService.searchFlights(origin, destination, date, adults);
    }

    /**
     * Search for cities/airports using Amadeus Locations API
     *
     * Example: GET /flights/locations?keyword=Delhi
     */
    @GetMapping("/locations")
    public JsonNode searchLocations(@RequestParam String keyword) throws Exception {
        return flightService.searchLocations(keyword);
    }
}
