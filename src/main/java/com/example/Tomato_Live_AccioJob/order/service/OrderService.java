package com.example.Tomato_Live_AccioJob.order.service;

import java.time.Instant;
import java.util.Collection;
import java.util.UUID;
import java.time.Duration;

import com.example.Tomato_Live_AccioJob.order.domain.Order;
import com.example.Tomato_Live_AccioJob.order.domain.OrderStatus;
import com.example.Tomato_Live_AccioJob.order.domain.OrderTransitionPolicy;
import com.example.Tomato_Live_AccioJob.order.dto.CreateOrderRequest;
import com.example.Tomato_Live_AccioJob.order.event.OutboxEvent;
import com.example.Tomato_Live_AccioJob.order.exception.InvalidOrderTransitionException;
import com.example.Tomato_Live_AccioJob.order.exception.OrderNotFoundException;
import com.example.Tomato_Live_AccioJob.order.repository.OrderRepository;
import com.example.Tomato_Live_AccioJob.order.repository.OutboxEventRepository;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final OutboxEventRepository outbox;
    private final StringRedisTemplate redis;

    public OrderService(OrderRepository orders, OutboxEventRepository outbox, StringRedisTemplate redis) {
        this.orders = orders;
        this.outbox = outbox;
        this.redis = redis;
    }

    public Order create(CreateOrderRequest request, Authentication authentication, String idempotencyKey) {
        requireRole(authentication, "ROLE_CUSTOMER");
        String redisKey = null;
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            redisKey = "order:idempotency:" + authentication.getName() + ":" + idempotencyKey;
            String existingId = redis.opsForValue().get(redisKey);
            if (existingId != null && !"PROCESSING".equals(existingId)) {
                return orders.findById(existingId).orElseThrow();
            }
            Boolean acquired = redis.opsForValue().setIfAbsent(redisKey, "PROCESSING", Duration.ofHours(24));
            if (!Boolean.TRUE.equals(acquired)) {
                throw new IllegalStateException("Order request is already being processed or has already completed");
            }
        }
        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setCustomerEmail(authentication.getName());
        order.setRestaurantId(request.restaurantId());
        order.setItems(request.items());
        order.setTotalAmount(request.totalAmount());
        order.setStatus(OrderStatus.PLACED);
        Instant now = Instant.now();
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        Order saved = orders.save(order);
        createOutbox(saved, "OrderCreated");
        if (redisKey != null) {
            redis.opsForValue().set(redisKey, saved.getId(), Duration.ofHours(24));
        }
        return saved;
    }

    public Order changeStatus(String orderId, OrderStatus target, Authentication authentication) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                Order order = orders.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
                String authority = primaryRole(authentication);
                if (!OrderTransitionPolicy.canAct(authority, order.getStatus(), target)) {
                    throw new InvalidOrderTransitionException(
                            "Transition " + order.getStatus() + " -> " + target + " is not allowed for " + authority);
                }
                if (target == OrderStatus.CANCELLED
                        && authority.equals("ROLE_CUSTOMER")
                        && !order.getCustomerEmail().equals(authentication.getName())) {
                    throw new AccessDeniedException("Cannot cancel another customer's order");
                }
                if (authority.equals("ROLE_RIDER")
                        && order.getRiderEmail() != null
                        && !order.getRiderEmail().equals(authentication.getName())) {
                    throw new AccessDeniedException("Order is assigned to another rider");
                }
                order.setStatus(target);
                order.setUpdatedAt(Instant.now());
                if (authority.equals("ROLE_RIDER")) {
                    order.setRiderEmail(authentication.getName());
                }
                Order saved = orders.save(order);
                createOutbox(saved, "OrderStatusChanged");
                return saved;
            } catch (OptimisticLockingFailureException ex) {
                if (attempt == 2) throw ex;
            }
        }
        throw new IllegalStateException("Unable to update order");
    }

    private void createOutbox(Order order, String eventType) {
        OutboxEvent event = new OutboxEvent();
        event.setId(UUID.randomUUID().toString());
        event.setAggregateId(order.getId());
        event.setEventType(eventType);
        event.setPayload("{\"orderId\":\"" + order.getId() + "\",\"status\":\"" + order.getStatus() + "\"}");
        event.setCreatedAt(Instant.now());
        outbox.save(event);
    }

    private void requireRole(Authentication authentication, String role) {
        if (!primaryRole(authentication).equals(role)) {
            throw new AccessDeniedException("Required role: " + role);
        }
    }

    private String primaryRole(Authentication authentication) {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("No role"));
    }
}
