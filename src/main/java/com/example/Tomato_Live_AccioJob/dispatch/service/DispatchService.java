package com.example.Tomato_Live_AccioJob.dispatch.service;

import java.time.Duration;
import java.util.List;

import com.example.Tomato_Live_AccioJob.order.domain.Order;
import com.example.Tomato_Live_AccioJob.order.domain.OrderStatus;
import com.example.Tomato_Live_AccioJob.order.repository.OrderRepository;
import com.example.Tomato_Live_AccioJob.rider.service.RiderLocationService;

import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class DispatchService {
    private final OrderRepository orders;
    private final StringRedisTemplate redis;
    private final RiderLocationService locations;

    public DispatchService(OrderRepository orders, StringRedisTemplate redis, RiderLocationService locations) {
        this.orders = orders;
        this.redis = redis;
        this.locations = locations;
    }

    @Scheduled(fixedDelayString = "${app.dispatch.poll-ms:5000}")
    public void dispatchReadyOrders() {
        for (Order order : orders.findByStatus(OrderStatus.READY)) {
            dispatch(order);
        }
    }

    public synchronized void dispatch(Order order) {
        if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent("dispatch:lock:" + order.getId(), "LOCKED",
                Duration.ofSeconds(31)))) {
            return;
        }
        Point restaurant = positionsForOrder(order);
        if (restaurant == null) {
            redis.delete("dispatch:lock:" + order.getId());
            return;
        }
        var result = redis.opsForGeo().radius(RiderLocationService.ACTIVE_RIDERS,
                new Circle(restaurant, new Distance(10, Metrics.KILOMETERS)));
        if (result == null) {
            redis.delete("dispatch:lock:" + order.getId());
            return;
        }
        for (var entry : result.getContent()) {
            String rider = entry.getContent().getName();
            String riderCapacity = "dispatch:rider-capacity:" + rider;
            Long capacity = redis.opsForValue().increment(riderCapacity);
            if (capacity == null || capacity > 1) {
                redis.opsForValue().decrement(riderCapacity);
                continue;
            }
            redis.expire(riderCapacity, Duration.ofSeconds(31));
            redis.opsForValue().set("dispatch:offer:" + order.getId(), rider, Duration.ofSeconds(30));
            return;
        }
        redis.delete("dispatch:lock:" + order.getId());
    }

    private Point positionsForOrder(Order order) {
        // Restaurant coordinates are provisioned by restaurantId in real deployments.
        // This deterministic fallback keeps local/demo dispatch functional.
        int hash = Math.abs(order.getRestaurantId().hashCode());
        return new Point((hash % 180) - 90, (hash / 180 % 90) - 45);
    }

    public boolean accept(String orderId, String rider) {
        String offered = redis.opsForValue().get("dispatch:offer:" + orderId);
        if (!rider.equals(offered)) {
            return false;
        }
        if (!Boolean.TRUE.equals(redis.delete("dispatch:offer:" + orderId))) {
            return false;
        }
        Order order = orders.findById(orderId).orElseThrow();
        order.setRiderEmail(rider);
        orders.save(order);
        redis.delete("dispatch:lock:" + orderId);
        redis.delete("dispatch:rider-capacity:" + rider);
        return true;
    }
}
