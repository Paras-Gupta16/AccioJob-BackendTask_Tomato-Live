package com.example.Tomato_Live_AccioJob.controller;

import com.example.Tomato_Live_AccioJob.constraints.ApplicationConstants;
import com.example.Tomato_Live_AccioJob.entity.LoginRequest;
import com.example.Tomato_Live_AccioJob.entity.LoginResponse;
import com.example.Tomato_Live_AccioJob.service.JWTService;
import com.example.Tomato_Live_AccioJob.service.RegistrationClassService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/app")
public class LoginController {

    private final JWTService jwtService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("api/login")
    public ResponseEntity<LoginResponse> apiLogin(@Valid @RequestBody LoginRequest loginRequest){

        Authentication authentication = UsernamePasswordAuthenticationToken
                .unauthenticated(loginRequest.username(),loginRequest.password());

        Authentication authenticationResponse = authenticationManager.authenticate(authentication);
        String jwt = jwtService.generateToken(authenticationResponse);

        return ResponseEntity.status(HttpStatus.OK)
                             .header(ApplicationConstants.JWT_HEADER, "Bearer " + jwt)
                             .body(new LoginResponse(HttpStatus.OK.getReasonPhrase(),jwt));
    }
}
