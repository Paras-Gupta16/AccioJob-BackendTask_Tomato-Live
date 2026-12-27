package com.example.Tomato_Live_AccioJob.dispatch.controller;

import com.example.Tomato_Live_AccioJob.dispatch.service.DispatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {
    private final DispatchService dispatch;

    public DispatchController(DispatchService dispatch) {
        this.dispatch = dispatch;
    }

    @PostMapping("/orders/{orderId}/accept")
    public ResponseEntity<Void> accept(@PathVariable String orderId, Authentication authentication) {
        return dispatch.accept(orderId, authentication.getName())
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(409).build();
    }
}
