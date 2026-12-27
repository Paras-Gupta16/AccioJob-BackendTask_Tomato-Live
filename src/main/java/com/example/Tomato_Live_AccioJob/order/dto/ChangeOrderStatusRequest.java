package com.example.Tomato_Live_AccioJob.order.dto;

import com.example.Tomato_Live_AccioJob.order.domain.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record ChangeOrderStatusRequest(@NotNull OrderStatus status) {}
