package com.example.Tomato_Live_AccioJob.rider.controller;

import com.example.Tomato_Live_AccioJob.rider.dto.RiderLocationRequest;
import com.example.Tomato_Live_AccioJob.rider.service.RiderLocationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/riders")
public class RiderLocationController {
    private final RiderLocationService locations;

    public RiderLocationController(RiderLocationService locations) {
        this.locations = locations;
    }

    @PostMapping("/location")
    public ResponseEntity<Void> ping(@Valid @RequestBody RiderLocationRequest request,
                                     Authentication authentication) {
        locations.ping(authentication.getName(), request.longitude(), request.latitude());
        return ResponseEntity.accepted().build();
    }
}
