package org.example.travel_booking_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class TravelBookingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelBookingSystemApplication.class, args);
    }

}
