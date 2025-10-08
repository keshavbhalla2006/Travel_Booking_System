package org.example.travel_booking_system_train.controller;

import org.example.travel_booking_system_train.model.Station;
import org.example.travel_booking_system_train.service.MetroBookingService;
import org.example.travel_booking_system_train.service.StationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
public class StationController {

    private final StationService stationService;
    private final MetroBookingService metroBookingService;

    public StationController(StationService stationService, MetroBookingService metroBookingService) {
        this.stationService = stationService;
        this.metroBookingService = metroBookingService;
    }

    @GetMapping
    public ResponseEntity<List<Station>> getAllStations() {
        return ResponseEntity.ok(stationService.getAllStations());
    }

    @PostMapping
    public ResponseEntity<Station> addStation(@RequestBody Station station) {
        return ResponseEntity.ok(stationService.addStation(station));
    }
    @GetMapping("/stations")
    public ResponseEntity<List<Station>> getStations() {
        return ResponseEntity.ok(stationService.getAllStations());
    }


}
