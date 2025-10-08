package org.example.travel_booking_system.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.travel_booking_system.client.MetroFeignClient;
import org.example.travel_booking_system.model.MetroBooking;
import org.example.travel_booking_system.model.MetroBookingRequest;
import org.example.travel_booking_system.model.Station;
import org.example.travel_booking_system.service.FlightService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class DashboardController {

    private final MetroFeignClient metroFeignClient;
    private final FlightService flightService;

    public DashboardController(MetroFeignClient metroFeignClient, FlightService flightService) {
        this.metroFeignClient = metroFeignClient;
        this.flightService = flightService;
    }

    // ✅ Metro dashboard
    @GetMapping("/dashboard/metro")
    public String metroDashboard(Model model, Authentication auth) {
        String username = auth.getName();

        // Fetch stations and bookings
        List<Station> stations = metroFeignClient.getAllStations();
        List<MetroBooking> bookings = metroFeignClient.getBookings(username);

        bookings.forEach(b -> {
            if (b.getStatus() == null) {
                b.setStatus("BOOKED");
            }
        });

        model.addAttribute("stations", stations);
        model.addAttribute("bookings", bookings);
        model.addAttribute("bookingRequest", new MetroBookingRequest());

        // Add empty flight results so Thymeleaf doesn’t break
        model.addAttribute("flights", Collections.emptyList());

        return "metro-dashboard";
    }

    @PostMapping("/dashboard/metro/book")
    public String bookTicket(@ModelAttribute MetroBookingRequest bookingRequest,
                             Authentication authentication) {
        String username = authentication.getName();
        metroFeignClient.bookTicket(username, bookingRequest);
        return "redirect:/dashboard/metro";
    }

    @PostMapping("/dashboard/metro/cancel/{id}")
    public String cancelBooking(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        metroFeignClient.cancelBooking(id, username);
        return "redirect:/dashboard/metro";
    }

    // ✅ Flight Search (Amadeus)
    @GetMapping("/dashboard/flights/search")
    public String searchFlights(@RequestParam String origin,
                                @RequestParam String destination,
                                @RequestParam String date,
                                @RequestParam(defaultValue = "1") int adults,
                                Authentication authentication,
                                Model model) throws Exception {

        // Fetch flights
        JsonNode response = flightService.searchFlights(origin, destination, date, adults);
        JsonNode flightsNode = response.get("data"); // Amadeus returns flights under "data"

        List<Map<String, String>> flightResults = new ArrayList<>();

        if (flightsNode != null && flightsNode.isArray()) {
            for (JsonNode flight : flightsNode) {
                try {
                    Map<String, String> f = new HashMap<>();
                    f.put("airline", flight.get("validatingAirlineCodes").get(0).asText());
                    f.put("origin", flight.get("itineraries").get(0).get("segments").get(0).get("departure").get("iataCode").asText());
                    f.put("destination", flight.get("itineraries").get(0).get("segments").get(0).get("arrival").get("iataCode").asText());
                    f.put("departureTime", flight.get("itineraries").get(0).get("segments").get(0).get("departure").get("at").asText());
                    f.put("price", flight.get("price").get("total").asText());
                    flightResults.add(f);
                } catch (Exception e) {
                    // Skip invalid flight entries
                }
            }
        }

        // Keep metro data also on page
        String username = authentication.getName();
        List<Station> stations = metroFeignClient.getAllStations();
        List<MetroBooking> bookings = metroFeignClient.getBookings(username);

        bookings.forEach(b -> {
            if (b.getStatus() == null) {
                b.setStatus("BOOKED");
            }
        });

        model.addAttribute("stations", stations);
        model.addAttribute("bookings", bookings);
        model.addAttribute("bookingRequest", new MetroBookingRequest());

        // Add parsed flight results
        model.addAttribute("flights", flightResults);

        return "metro-dashboard";
    }
}
