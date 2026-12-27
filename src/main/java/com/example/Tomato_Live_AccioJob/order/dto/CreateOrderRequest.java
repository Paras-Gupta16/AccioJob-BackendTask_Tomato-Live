package com.example.Tomato_Live_AccioJob.order.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(
        @NotBlank String restaurantId,
        @NotEmpty List<@NotBlank String> items,
        @Positive BigDecimal totalAmount
) {}
