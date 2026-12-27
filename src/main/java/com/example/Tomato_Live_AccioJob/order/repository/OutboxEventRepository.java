package com.example.Tomato_Live_AccioJob.order.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.Tomato_Live_AccioJob.order.event.OutboxEvent;

public interface OutboxEventRepository extends MongoRepository<OutboxEvent, String> {
    List<OutboxEvent> findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();
}
