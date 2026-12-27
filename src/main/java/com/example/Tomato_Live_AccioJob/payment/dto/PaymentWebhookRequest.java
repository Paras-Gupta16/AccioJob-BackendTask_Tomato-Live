package com.example.Tomato_Live_AccioJob.payment.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentWebhookRequest(
        @NotBlank String eventId,
        @NotBlank String orderId,
        @NotBlank String status) {
}
