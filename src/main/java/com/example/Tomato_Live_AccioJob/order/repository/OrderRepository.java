package com.example.Tomato_Live_AccioJob.order.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.Tomato_Live_AccioJob.order.domain.Order;

public interface OrderRepository extends MongoRepository<Order, String> {
    List<Order> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);
}
