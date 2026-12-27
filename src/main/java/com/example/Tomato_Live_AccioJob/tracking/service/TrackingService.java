package com.example.Tomato_Live_AccioJob.tracking.service;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.example.Tomato_Live_AccioJob.order.domain.Order;
import com.example.Tomato_Live_AccioJob.order.repository.OrderRepository;
import com.example.Tomato_Live_AccioJob.rider.service.RiderLocationService;
import com.example.Tomato_Live_AccioJob.tracking.dto.TrackingSnapshot;

import org.springframework.data.geo.Point;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class TrackingService {
    private final OrderRepository orders;
    private final RiderLocationService locations;
    private final Map<String, Map<String, SseEmitter>> subscribers = new ConcurrentHashMap<>();

    public TrackingService(OrderRepository orders, RiderLocationService locations) {
        this.orders = orders;
        this.locations = locations;
    }

    public TrackingSnapshot snapshot(String orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        Point point = order.getRiderEmail() == null ? null : locations.position(order.getRiderEmail());
        long eta = point == null ? 900 : Math.round(pointDistance(point) / 8.33);
        return new TrackingSnapshot(orderId, order.getStatus(),
                point == null ? null : point.getX(), point == null ? null : point.getY(), eta);
    }

    private double pointDistance(Point point) {
        // Demo ETA uses a fixed 5 km destination distance; production uses route distance.
        return 5000;
    }

    public void subscribe(String orderId, SseEmitter emitter) {
        subscribers.computeIfAbsent(orderId, ignored -> new ConcurrentHashMap<>())
                .put(emitter.toString(), emitter);
        emitter.onCompletion(() -> subscribers.get(orderId).remove(emitter.toString()));
        emitter.onTimeout(() -> subscribers.get(orderId).remove(emitter.toString()));
    }

    @Scheduled(fixedDelayString = "${app.tracking.broadcast-ms:2000}")
    public void broadcast() {
        subscribers.keySet().forEach(orderId -> {
            TrackingSnapshot snapshot = snapshot(orderId);
            subscribers.get(orderId).values().forEach(emitter -> {
                try {
                    emitter.send(snapshot);
                } catch (IOException | IllegalStateException e) {
                    emitter.complete();
                }
            });
        });
    }
}
