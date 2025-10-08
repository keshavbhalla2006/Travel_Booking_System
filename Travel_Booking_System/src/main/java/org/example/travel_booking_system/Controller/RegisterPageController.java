package org.example.travel_booking_system.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RegisterPageController {

    @GetMapping("/register")
    public String registerPage() {
        return "register"; // resolves to templates/register.html
    }
}

