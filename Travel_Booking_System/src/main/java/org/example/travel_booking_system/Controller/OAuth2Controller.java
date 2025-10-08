package org.example.travel_booking_system.Controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OAuth2Controller {

    @GetMapping("/oauth2/success")
    public String success(@AuthenticationPrincipal OAuth2User oauthUser) {
        if (oauthUser == null) {
            return "redirect:/login";
        }
        return "redirect:/dashboard/metro"; // 👈 let AccountController handle it
    }

}

