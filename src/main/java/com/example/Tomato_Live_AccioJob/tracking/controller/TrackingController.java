package com.example.Tomato_Live_AccioJob.tracking.controller;

import com.example.Tomato_Live_AccioJob.tracking.dto.TrackingSnapshot;
import com.example.Tomato_Live_AccioJob.tracking.service.TrackingService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {
    private final TrackingService tracking;

    public TrackingController(TrackingService tracking) {
        this.tracking = tracking;
    }

    @GetMapping("/{orderId}")
    public TrackingSnapshot snapshot(@PathVariable String orderId) {
        return tracking.snapshot(orderId);
    }

    @GetMapping(value = "/{orderId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable String orderId) {
        SseEmitter emitter = new SseEmitter(300_000L);
        tracking.subscribe(orderId, emitter);
        return emitter;
    }
}
