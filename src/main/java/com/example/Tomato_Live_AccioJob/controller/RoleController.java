package com.example.Tomato_Live_AccioJob.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/app")
public class RoleController {

    @GetMapping("/customer/profile")
    public String customerProfile(Authentication authentication) {
        return "Customer access for " + authentication.getName();
    }

    @GetMapping("/restaurant/profile")
    public String restaurantProfile(Authentication authentication) {
        return "Restaurant access for " + authentication.getName();
    }

    @GetMapping("/rider/profile")
    public String riderProfile(Authentication authentication) {
        return "Rider access for " + authentication.getName();
    }

    @GetMapping("/admin/profile")
    public String adminProfile(Authentication authentication) {
        return "Admin access for " + authentication.getName();
    }
}
