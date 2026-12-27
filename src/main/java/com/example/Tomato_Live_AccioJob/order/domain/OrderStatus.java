package com.example.Tomato_Live_AccioJob.order.domain;

public enum OrderStatus {
    CREATED,
    ACCEPTED,
    PREPARING,
    READY_FOR_PICKUP,
    PICKED_UP,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED
}
