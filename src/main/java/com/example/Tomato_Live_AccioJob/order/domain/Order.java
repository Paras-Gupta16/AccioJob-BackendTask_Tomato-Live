package com.example.Tomato_Live_AccioJob.order.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document("orders")
@Getter
@Setter
public class Order {
    @Id
    private String id;
    private String customerEmail;
    private String restaurantId;
    private String riderEmail;
    private List<String> items = new ArrayList<>();
    private BigDecimal totalAmount;
    private OrderStatus status = OrderStatus.CREATED;
    private boolean paid;
    private String paymentEventId;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;
}
