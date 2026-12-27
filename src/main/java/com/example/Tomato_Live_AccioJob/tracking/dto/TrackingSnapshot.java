package com.example.Tomato_Live_AccioJob.tracking.dto;

import com.example.Tomato_Live_AccioJob.order.domain.OrderStatus;

public record TrackingSnapshot(String orderId, OrderStatus status, Double longitude,
                               Double latitude, long etaSeconds) {
}
