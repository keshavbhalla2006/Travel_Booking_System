package org.example.travel_booking_system.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class LoginPageController {

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // resolves to templates/login.html
    }
}

