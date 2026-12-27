package com.example.Tomato_Live_AccioJob.support.service;

import java.time.Duration;
import java.time.Instant;

import com.example.Tomato_Live_AccioJob.order.domain.Order;
import com.example.Tomato_Live_AccioJob.support.dto.SupportRequest;
import com.example.Tomato_Live_AccioJob.support.dto.SupportResponse;
import org.springframework.stereotype.Service;

@Service
public class SupportService {
    private final OrderLookupTool orderLookup;

    public SupportService(OrderLookupTool orderLookup) {
        this.orderLookup = orderLookup;
    }

    public SupportResponse ask(SupportRequest request) {
        Order order = orderLookup.lookup(request.orderId()); // tool call; no invented status
        if (order == null) {
            return new SupportResponse("I could not find that order.", "ORDER_NOT_FOUND");
        }
        String question = request.question().toLowerCase();
        String answer;
        if (question.contains("where")) {
            answer = "Order " + order.getId() + " is currently " + order.getStatus()
                    + (order.getRiderEmail() == null ? "." : " and rider " + order.getRiderEmail() + " is assigned.");
        } else if (question.contains("late")) {
            answer = "Order " + order.getId() + " is " + order.getStatus()
                    + ". " + classifyLate(order);
        } else {
            answer = "I can answer where the order is or why it may be late. Current status: " + order.getStatus() + ".";
        }
        return new SupportResponse(answer, classifyDelayReason(order));
    }

    private String classifyLate(Order order) {
        if (order.getUpdatedAt() != null
                && Duration.between(order.getUpdatedAt(), Instant.now()).toMinutes() > 45) {
            return "It has been in the current status for over 45 minutes.";
        }
        return "No confirmed delay is available from the order data.";
    }

    private String classifyDelayReason(Order order) {
        if (order.getUpdatedAt() == null) return "UNKNOWN";
        if (Duration.between(order.getUpdatedAt(), Instant.now()).toMinutes() > 45) {
            return "LONG_CURRENT_STATUS";
        }
        return "NONE_REPORTED";
    }
}
