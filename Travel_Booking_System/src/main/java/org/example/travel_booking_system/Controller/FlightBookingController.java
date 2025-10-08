package org.example.travel_booking_system.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.travel_booking_system.model.FlightBooking;
import org.example.travel_booking_system.repository.FlightBookingRepository;
import org.example.travel_booking_system.repository.FlightRepository;
import org.example.travel_booking_system.service.RazorpayService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/flights/bookings") // ✅ prefixed with /api for clarity
public class FlightBookingController {

    private final FlightRepository flightRepo;
    private final FlightBookingRepository bookingRepo;
    private final RazorpayService razorpayService;

    public FlightBookingController(FlightRepository flightRepo,
                                   FlightBookingRepository bookingRepo,
                                   RazorpayService razorpayService) {
        this.flightRepo = flightRepo;
        this.bookingRepo = bookingRepo;
        this.razorpayService = razorpayService;
    }

    // ✅ Step 1: Create Razorpay order (basic)
        @PostMapping("/create")
        public ResponseEntity<?> bookFlight(@RequestParam String flightId, Authentication auth) {
            String username = auth.getName();
            BigDecimal amount = new BigDecimal("4970.04"); // test amount
            String currency = "INR";

            try {
                String receipt = "rcpt_" + System.currentTimeMillis();
                JsonNode orderNode = razorpayService.createOrder(amount, currency, receipt);
                String orderId = orderNode.get("id").asText();

                FlightBooking booking = new FlightBooking();
                booking.setUsername(username);
                booking.setExternalFlightId(flightId);
                booking.setAmount(amount);
                booking.setCurrency(currency);
                booking.setRazorpayOrderId(orderId);
                booking.setStatus("CREATED");
                bookingRepo.save(booking);

                return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "orderId", orderId,
                        "amount", amount,
                        "currency", currency,
                        "razorpayKey", razorpayService.getKey(),
                        "bookingId", booking.getId()
                ));
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                        "status", "error",
                        "message", e.getMessage()
                ));
            }
        }


    // ✅ Step 1 (alternative): Create booking with details from frontend
    @PostMapping("/createWithDetails")
    public ResponseEntity<?> createBookingWithDetails(@RequestBody Map<String, Object> flightData,
                                                      Authentication auth) {
        String username = auth.getName();

        try {
            String flightId = (String) flightData.get("flightId");
            String airline = (String) flightData.get("airline");
            String origin = (String) flightData.get("origin");
            String destination = (String) flightData.get("destination");
            Object priceObj = flightData.get("price");
            String currency = flightData.getOrDefault("currency", "INR").toString();

            if (flightId == null || priceObj == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "error",
                        "message", "Missing flight data"
                ));
            }

            BigDecimal amount = new BigDecimal(priceObj.toString());

            String receipt = "rcpt_" + System.currentTimeMillis();
            JsonNode orderNode = razorpayService.createOrder(amount, currency, receipt);
            String orderId = orderNode.get("id").asText();

            FlightBooking booking = new FlightBooking();
            booking.setUsername(username);
            booking.setExternalFlightId(flightId);
            booking.setAirline(airline);
            booking.setOrigin(origin);
            booking.setDestination(destination);
            booking.setAmount(amount);
            booking.setCurrency(currency);
            booking.setRazorpayOrderId(orderId);
            booking.setStatus("CREATED");
            bookingRepo.save(booking);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "orderId", orderId,
                    "amount", amount,
                    "currency", currency,
                    "razorpayKey", razorpayService.getKey(),
                    "bookingId", booking.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }


    // ✅ Step 2: Verify payment and save booking
    @PostMapping("/verify")
    public ResponseEntity<?> verifyAndSave(@RequestBody Map<String, Object> payload,
                                           Authentication auth) {
        String username = auth.getName();

        try {
            String razorpayOrderId = (String) payload.get("razorpay_order_id");
            String razorpayPaymentId = (String) payload.get("razorpay_payment_id");
            String razorpaySignature = (String) payload.get("razorpay_signature");

            if (razorpayOrderId == null || razorpayPaymentId == null || razorpaySignature == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "error",
                        "message", "Missing Razorpay payment details"
                ));
            }

            String airline = (String) payload.get("airline");
            String origin = (String) payload.get("origin");
            String destination = (String) payload.get("destination");
            String priceStr = payload.get("price").toString();
            String currency = payload.getOrDefault("currency", "INR").toString();
            BigDecimal amount = new BigDecimal(priceStr);

            boolean ok = razorpayService.verifySignature(razorpayOrderId, razorpayPaymentId, razorpaySignature);

            if (!ok) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "error",
                        "message", "Invalid Razorpay signature"
                ));
            }

            FlightBooking booking = new FlightBooking();
            booking.setUsername(username);
            booking.setAirline(airline);
            booking.setOrigin(origin);
            booking.setDestination(destination);
            booking.setAmount(amount);
            booking.setCurrency(currency);
            booking.setRazorpayOrderId(razorpayOrderId);
            booking.setRazorpayPaymentId(razorpayPaymentId);
            booking.setStatus("PAID");
            bookingRepo.save(booking);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Payment verified and booking saved",
                    "bookingId", booking.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
    @RestControllerAdvice
    public class GlobalExceptionHandler {
        @ExceptionHandler(Exception.class)
        public ResponseEntity<?> handleException(Exception ex) {
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", ex.getMessage()
            ));
        }
    }

}
