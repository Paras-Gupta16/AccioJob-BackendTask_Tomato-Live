package com.example.Tomato_Live_AccioJob.payment.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.example.Tomato_Live_AccioJob.order.domain.Order;
import com.example.Tomato_Live_AccioJob.order.domain.OrderStatus;
import com.example.Tomato_Live_AccioJob.order.repository.OrderRepository;
import com.example.Tomato_Live_AccioJob.payment.dto.PaymentWebhookRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.bson.Document;

@Service
public class PaymentWebhookService {
    private final OrderRepository orders;
    private final MongoTemplate mongo;
    private final String secret;

    public PaymentWebhookService(OrderRepository orders, MongoTemplate mongo,
                                 @Value("${app.payment.webhook-secret:development-payment-secret}") String secret) {
        this.orders = orders;
        this.mongo = mongo;
        this.secret = secret;
    }

    public void process(PaymentWebhookRequest request, String signature) {
        String payload = request.eventId() + ":" + request.orderId() + ":" + request.status();
        if (!constantTimeEquals(signature, hmac(payload))) {
            throw new AccessDeniedException("Invalid payment signature");
        }
        if (mongo.exists(Query.query(Criteria.where("eventId").is(request.eventId())),
                "payment_events")) {
            return;
        }
        mongo.insert(new Document()
                .append("_id", request.eventId())
                .append("eventId", request.eventId())
                .append("orderId", request.orderId())
                .append("status", request.status()), "payment_events");
        if (!"succeeded".equalsIgnoreCase(request.status())) {
            return;
        }
        Order order = orders.findById(request.orderId()).orElseThrow();
        order.setPaid(true);
        order.setPaymentEventId(request.eventId());
        if (order.getStatus() == OrderStatus.PLACED) {
            order.setStatus(OrderStatus.ACCEPTED);
        }
        orders.save(order);
    }

    private String hmac(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private boolean constantTimeEquals(String left, String right) {
        return left != null && java.security.MessageDigest.isEqual(
                left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8));
    }
}
