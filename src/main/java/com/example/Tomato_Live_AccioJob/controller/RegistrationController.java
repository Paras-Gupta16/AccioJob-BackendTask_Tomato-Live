package com.example.Tomato_Live_AccioJob.controller;

import java.time.Instant;

import com.example.Tomato_Live_AccioJob.entity.Role;
import com.example.Tomato_Live_AccioJob.dto.RegistrationRequest;
import com.example.Tomato_Live_AccioJob.dto.RegistrationResponse;
import com.example.Tomato_Live_AccioJob.service.RegistrationClassService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/app")
public class RegistrationController {

    private final RegistrationClassService registrationClassService;

    public RegistrationController(RegistrationClassService registrationClassService) {
        this.registrationClassService = registrationClassService;
    }

    private static final Logger log = LoggerFactory.getLogger(RegistrationController.class);

    @PostMapping("/customer/register")
    public ResponseEntity<RegistrationResponse> registerCustomer(@Valid @RequestBody RegistrationRequest request) {
        RegistrationResponse response = registrationClassService.addUser(request, Role.CUSTOMER);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/restaurant/register")
    public ResponseEntity<RegistrationResponse> registerRestaurant(@Valid @RequestBody RegistrationRequest request) {
        RegistrationResponse response = registrationClassService.addUser(request, Role.RESTAURANT);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/rider/register")
    public ResponseEntity<RegistrationResponse> registerRider(@Valid @RequestBody RegistrationRequest request) {
        RegistrationResponse response = registrationClassService.addUser(request, Role.RIDER);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/admin/register")
    public ResponseEntity<RegistrationResponse> registerAdmin(@Valid @RequestBody RegistrationRequest request) {
        RegistrationResponse response = registrationClassService.addUser(request, Role.ADMIN);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


}
