package com.example.Tomato_Live_AccioJob.order.event;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document("order_outbox")
@Getter
@Setter
public class OutboxEvent {
    @Id
    private String id;
    private String aggregateId;
    private String eventType;
    private String payload;
    private Instant createdAt;
    private Instant publishedAt;
    private int attempts;
}
