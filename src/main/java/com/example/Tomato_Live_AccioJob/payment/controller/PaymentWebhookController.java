package com.example.Tomato_Live_AccioJob.payment.controller;

import com.example.Tomato_Live_AccioJob.payment.dto.PaymentWebhookRequest;
import com.example.Tomato_Live_AccioJob.payment.service.PaymentWebhookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentWebhookController {
    private final PaymentWebhookService payments;

    public PaymentWebhookController(PaymentWebhookService payments) {
        this.payments = payments;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@Valid @RequestBody PaymentWebhookRequest request,
                                        @RequestHeader("X-Payment-Signature") String signature) {
        payments.process(request, signature);
        return ResponseEntity.ok().build();
    }
}
