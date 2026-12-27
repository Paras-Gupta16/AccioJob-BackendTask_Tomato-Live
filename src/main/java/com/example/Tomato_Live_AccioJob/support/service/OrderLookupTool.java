package com.example.Tomato_Live_AccioJob.support.service;

import com.example.Tomato_Live_AccioJob.order.domain.Order;
import com.example.Tomato_Live_AccioJob.order.repository.OrderRepository;
import org.springframework.stereotype.Component;

@Component
public class OrderLookupTool {
    private final OrderRepository orders;

    public OrderLookupTool(OrderRepository orders) {
        this.orders = orders;
    }

    public Order lookup(String orderId) {
        return orders.findById(orderId).orElse(null);
    }
}
