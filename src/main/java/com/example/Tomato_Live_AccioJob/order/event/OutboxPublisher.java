package com.example.Tomato_Live_AccioJob.order.event;

import com.example.Tomato_Live_AccioJob.order.repository.OutboxEventRepository;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxEventRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final String topic;

    public OutboxPublisher(OutboxEventRepository outbox,
                           KafkaTemplate<String, String> kafka,
                           @Value("${app.kafka.topic:order-events}") String topic) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-delay-ms:1000}")
    public void publishPending() {
        for (OutboxEvent event : outbox.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            try {
                kafka.send(topic, event.getAggregateId(), event.getPayload()).get();
                event.setPublishedAt(Instant.now());
                outbox.save(event);
            } catch (Exception ex) {
                event.setAttempts(event.getAttempts() + 1);
                outbox.save(event);
                log.warn("Unable to publish outbox event {} (attempt {})", event.getId(), event.getAttempts(), ex);
            }
        }
    }
}
