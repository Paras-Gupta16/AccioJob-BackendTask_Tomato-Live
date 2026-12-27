package com.example.Tomato_Live_AccioJob.order.controller;

import com.example.Tomato_Live_AccioJob.order.domain.Order;
import com.example.Tomato_Live_AccioJob.order.dto.ChangeOrderStatusRequest;
import com.example.Tomato_Live_AccioJob.order.dto.CreateOrderRequest;
import com.example.Tomato_Live_AccioJob.order.service.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Order> create(@Valid @RequestBody CreateOrderRequest request,
                                        Authentication authentication,
                                        @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orders.create(request, authentication, idempotencyKey));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<Order> changeStatus(@PathVariable String orderId,
                                              @Valid @RequestBody ChangeOrderStatusRequest request,
                                              Authentication authentication) {
        return ResponseEntity.ok(orders.changeStatus(orderId, request.status(), authentication));
    }
}
