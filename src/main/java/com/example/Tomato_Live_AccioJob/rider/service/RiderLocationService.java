package com.example.Tomato_Live_AccioJob.rider.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class RiderLocationService {
    public static final String ACTIVE_RIDERS = "riders:geo";
    public static final String LAST_PING = "riders:last-ping";

    private final StringRedisTemplate redis;

    public RiderLocationService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void ping(String rider, double longitude, double latitude) {
        redis.opsForGeo().add(ACTIVE_RIDERS, new Point(longitude, latitude), rider);
        redis.opsForZSet().add(LAST_PING, rider, Instant.now().toEpochMilli());
        redis.expire(ACTIVE_RIDERS, Duration.ofHours(1));
    }

    @Scheduled(fixedDelayString = "${app.rider.offline-check-ms:15000}")
    public void removeSilentRiders() {
        long cutoff = Instant.now().minusSeconds(60).toEpochMilli();
        var silent = redis.opsForZSet().rangeByScore(LAST_PING, 0, cutoff);
        if (silent == null || silent.isEmpty()) {
            return;
        }
        redis.opsForGeo().remove(ACTIVE_RIDERS, silent.toArray(String[]::new));
        redis.opsForZSet().remove(LAST_PING, silent.toArray(Object[]::new));
    }

    public Point position(String rider) {
        var positions = redis.opsForGeo().position(ACTIVE_RIDERS, rider);
        return positions == null || positions.isEmpty() || positions.get(0) == null ? null : positions.get(0);
    }
}
